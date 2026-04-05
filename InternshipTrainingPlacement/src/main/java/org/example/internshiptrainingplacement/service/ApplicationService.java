package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.example.internshiptrainingplacement.dto.ApplicationCreateRequest;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.ApplicationStatusUpdateRequest;
import org.example.internshiptrainingplacement.dto.PlacementDriveResponse;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationMentorApproval;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.MentorApprovalDecisionStatus;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentSkill;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ConflictException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationMentorApprovalRepository;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.DriveRoundRepository;
import org.example.internshiptrainingplacement.repository.FacultyMentorRepository;
import org.example.internshiptrainingplacement.repository.PlacementDriveRepository;
import org.example.internshiptrainingplacement.repository.StudentSkillRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> VALID_TRANSITIONS = Map.ofEntries(
            Map.entry(ApplicationStatus.APPLIED, Set.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.IN_PROGRESS, ApplicationStatus.REJECTED)),
            Map.entry(ApplicationStatus.APPROVED_BY_MENTOR, Set.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.IN_PROGRESS, ApplicationStatus.REJECTED)),
            Map.entry(ApplicationStatus.IN_PROGRESS, Set.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.INTERVIEWED, ApplicationStatus.PLACED, ApplicationStatus.REJECTED)),
            Map.entry(ApplicationStatus.SHORTLISTED, Set.of(ApplicationStatus.IN_PROGRESS, ApplicationStatus.INTERVIEWED, ApplicationStatus.REJECTED)),
            Map.entry(ApplicationStatus.INTERVIEWED, Set.of(ApplicationStatus.PLACED, ApplicationStatus.OFFERED, ApplicationStatus.REJECTED)),
            Map.entry(ApplicationStatus.PLACED, Set.of(ApplicationStatus.OFFERED, ApplicationStatus.WITHDRAWN)),
            Map.entry(ApplicationStatus.OFFERED, Set.of(ApplicationStatus.WITHDRAWN)),
            Map.entry(ApplicationStatus.REJECTED, Set.of()),
            Map.entry(ApplicationStatus.WITHDRAWN, Set.of())
    );

    private final AuthenticatedStudentService authenticatedStudentService;
    private final AuthenticatedRecruiterService authenticatedRecruiterService;
    private final ApplicationRepository applicationRepository;
    private final PlacementDriveRepository driveRepository;
    private final DriveRoundRepository driveRoundRepository;
    private final FacultyMentorRepository facultyMentorRepository;
    private final ApplicationMentorApprovalRepository applicationMentorApprovalRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final ReadinessService readinessService;
    private final DepartmentCatalogService departmentCatalogService;

    public ApplicationService(AuthenticatedStudentService authenticatedStudentService,
                              AuthenticatedRecruiterService authenticatedRecruiterService,
                              ApplicationRepository applicationRepository,
                              PlacementDriveRepository driveRepository,
                              DriveRoundRepository driveRoundRepository,
                              FacultyMentorRepository facultyMentorRepository,
                              ApplicationMentorApprovalRepository applicationMentorApprovalRepository,
                              StudentSkillRepository studentSkillRepository,
                              ReadinessService readinessService,
                              DepartmentCatalogService departmentCatalogService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.authenticatedRecruiterService = authenticatedRecruiterService;
        this.applicationRepository = applicationRepository;
        this.driveRepository = driveRepository;
        this.driveRoundRepository = driveRoundRepository;
        this.facultyMentorRepository = facultyMentorRepository;
        this.applicationMentorApprovalRepository = applicationMentorApprovalRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.readinessService = readinessService;
        this.departmentCatalogService = departmentCatalogService;
    }

    @Transactional
    public ApplicationResponse apply(ApplicationCreateRequest request) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        PlacementDrive drive = driveRepository.findById(request.driveId())
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found"));

        if (drive.getStatus() != DriveStatus.PUBLISHED) {
            throw new ConflictException("Drive is no longer accepting applications");
        }

        if (driveRoundRepository.countByDriveDriveId(drive.getDriveId()) > 0) {
            throw new ConflictException("Drive is no longer accepting applications");
        }

        if (drive.getApplicationDeadline() != null && drive.getApplicationDeadline().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Application deadline has passed");
        }

        if (applicationRepository.existsByStudentStudentIdAndPlacementDriveDriveId(student.getStudentId(), drive.getDriveId())) {
            throw new ConflictException("You have already applied for this drive");
        }

        // Eligibility Checks
        checkEligibility(student, drive);

        BigDecimal latestReadiness = readinessService.getLatestTotalScoreForStudent(student.getStudentId());

        Application application = new Application();
        application.setStudent(student);
        application.setCompany(drive.getCompany());
        application.setPlacementDrive(drive);
        if (student.getDepartment() == null || student.getDepartment().isBlank()) {
            throw new BadRequestException("Student department is required for mentor approval");
        }

        String normalizedStudentDepartment = departmentCatalogService.normalizeToCode(student.getDepartment())
            .orElseThrow(() -> new BadRequestException("Student department is invalid. Please contact placement cell support to update your department information."));

        Set<String> mentorDepartmentSearchValues = departmentCatalogService.mentorDepartmentSearchValues(normalizedStudentDepartment);
        java.util.List<FacultyMentor> activeMentors = facultyMentorRepository
            .findAllActiveByDepartmentIn(mentorDepartmentSearchValues);
        if (activeMentors.isEmpty()) {
            throw new BadRequestException("No active faculty mentor is assigned to your department. Please contact the placement cell for assistance.");
        }
        if (activeMentors.size() > 1) {
            throw new BadRequestException("Multiple active faculty mentors are configured for your department");
        }

        FacultyMentor departmentMentor = activeMentors.get(0);
        application.setStatus(ApplicationStatus.PENDING_MENTOR_APPROVAL.getValue());
        application.setReadinessScoreAtApply(latestReadiness);

        Application saved = applicationRepository.save(application);

        ApplicationMentorApproval approval = new ApplicationMentorApproval();
        approval.setApplication(saved);
        approval.setMentor(departmentMentor);
        approval.setDecisionStatus(MentorApprovalDecisionStatus.PENDING.getValue());
        applicationMentorApprovalRepository.save(approval);

        return toResponse(saved);
    }

    private void checkEligibility(Student student, PlacementDrive drive) {
        BigDecimal studentCgpa = student.getCgpa() != null ? student.getCgpa() : BigDecimal.ZERO;
        BigDecimal minCgpa = drive.getMinCgpa() != null ? drive.getMinCgpa() : BigDecimal.ZERO;
        if (studentCgpa.compareTo(minCgpa) < 0) {
            throw new BadRequestException("Ineligible: minimum CGPA required is " + minCgpa);
        }

        BigDecimal latestReadiness = readinessService.getLatestTotalScoreForStudent(student.getStudentId());
        BigDecimal minReadiness = drive.getMinReadinessScore() != null ? drive.getMinReadinessScore() : BigDecimal.ZERO;
        if (latestReadiness.compareTo(minReadiness) < 0) {
            throw new BadRequestException("Ineligible: minimum readiness score required is " + minReadiness);
        }

        if (drive.getGraduationYear() != null && student.getGraduationYear() != null &&
            !drive.getGraduationYear().equals(student.getGraduationYear())) {
             throw new BadRequestException("Ineligible: intended for graduation year " + drive.getGraduationYear());
        }

        Set<String> allowedDepartmentCodes = departmentCatalogService.normalizedCodeSetFromCsv(drive.getAllowedDepartmentsCsv());
        if (!allowedDepartmentCodes.isEmpty() && student.getDepartment() != null && !student.getDepartment().isBlank()) {
            String studentDepartmentCode = departmentCatalogService.normalizeToCodeOrSameUppercase(student.getDepartment());
            if (!allowedDepartmentCodes.contains(studentDepartmentCode)) {
                throw new BadRequestException("Ineligible: your department is not allowed for this drive");
            }
        }
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> getMyApplications(Pageable pageable) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        return applicationRepository.findByStudentStudentId(student.getStudentId(), pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getMyApplication(Long applicationId) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        Application application = applicationRepository.findByApplicationIdAndStudentStudentId(applicationId, student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        return toResponse(application);
    }

    @Transactional
    public ApplicationResponse updateApplicationStatus(Long applicationId, ApplicationStatusUpdateRequest request) {
        Company recruiterCompany = authenticatedRecruiterService.getRecruiterCompany();
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        if (!application.getCompany().getCompanyId().equals(recruiterCompany.getCompanyId())) {
            throw new BadRequestException("Recruiter is not allowed to update this application");
        }

        ApplicationStatus currentStatus = parseStatus(application.getStatus());
        ApplicationStatus nextStatus = parseStatus(request.status());

        if (!VALID_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(nextStatus)) {
            throw new BadRequestException("Invalid transition: " + currentStatus.getValue() + " -> " + nextStatus.getValue());
        }

        application.setStatus(nextStatus.getValue());
        if (request.notes() != null && !request.notes().isBlank()) {
            application.setNotes(request.notes().trim());
        }
        application.setUpdatedAt(LocalDateTime.now());

        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<PlacementDriveResponse> getEligibleDrives() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        Set<String> normalizedStudentSkills = studentSkillRepository
                .findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(student.getStudentId())
                .stream()
                .map(StudentSkill::getSkillName)
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        BigDecimal latestReadiness = readinessService.getLatestTotalScoreForStudent(student.getStudentId());

        return driveRepository.findOpenStudentEligibleDriveCandidates().stream()
                .map(drive -> {
                    List<String> reasons = collectIneligibilityReasons(student, drive, latestReadiness);
                    boolean eligible = reasons.isEmpty();

                    String requiredSkillsRaw = resolveRequiredSkillsValue(drive);
                    List<String> requiredSkills = parseSkills(requiredSkillsRaw);
                    int matchScore = eligible ? calculateMatchScore(normalizedStudentSkills, requiredSkills) : 0;

                    PlacementDriveResponse response = mapDriveToResponse(drive);
                    response.setRequiredSkills(requiredSkills);
                    response.setRequiredSkillsCsv(requiredSkillsRaw);
                    response.setMatchScore(matchScore);
                    response.setEligible(eligible);
                    response.setIneligibilityReasons(reasons);
                    return response;
                })
                .sorted((a, b) -> {
                    if (a.isEligible() != b.isEligible()) {
                        return a.isEligible() ? -1 : 1;
                    }
                    return Integer.compare(b.getMatchScore(), a.getMatchScore());
                })
                .collect(Collectors.toList());
    }

    private List<String> collectIneligibilityReasons(Student student, PlacementDrive drive, BigDecimal latestReadiness) {
        List<String> reasons = new ArrayList<>();

        BigDecimal studentCgpa = student.getCgpa() != null ? student.getCgpa() : BigDecimal.ZERO;
        BigDecimal minCgpa = drive.getMinCgpa() != null ? drive.getMinCgpa() : BigDecimal.ZERO;
        if (studentCgpa.compareTo(minCgpa) < 0) {
            reasons.add("Minimum CGPA required is " + minCgpa + " (yours: " + studentCgpa + ")");
        }

        BigDecimal minReadiness = drive.getMinReadinessScore() != null ? drive.getMinReadinessScore() : BigDecimal.ZERO;
        if (latestReadiness.compareTo(minReadiness) < 0) {
            reasons.add("Minimum readiness score required is " + minReadiness + " (yours: " + latestReadiness + ")");
        }

        if (drive.getGraduationYear() != null && student.getGraduationYear() != null &&
                !drive.getGraduationYear().equals(student.getGraduationYear())) {
            reasons.add("Intended for graduation year " + drive.getGraduationYear());
        }

        Set<String> allowedDepartmentCodes = departmentCatalogService.normalizedCodeSetFromCsv(drive.getAllowedDepartmentsCsv());
        if (!allowedDepartmentCodes.isEmpty() && student.getDepartment() != null && !student.getDepartment().isBlank()) {
            String studentDepartmentCode = departmentCatalogService.normalizeToCodeOrSameUppercase(student.getDepartment());
            if (!allowedDepartmentCodes.contains(studentDepartmentCode)) {
                reasons.add("Your department is not eligible for this drive");
            }
        }

        return reasons;
    }

    private ApplicationStatus parseStatus(String value) {
        try {
            return ApplicationStatus.fromValue(value);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unsupported application status: " + value);
        }
    }

    private ApplicationResponse toResponse(Application application) {
        return new ApplicationResponse(
                application.getApplicationId(),
                application.getStudent().getStudentId(),
                application.getStudent().getFullName(),
                application.getStudent().getCollegeRollNo(),
                application.getStudent().getDepartment(),
                application.getStudent().getGraduationYear(),
                application.getStudent().getCgpa(),
                application.getCompany().getCompanyId(),
                application.getCompany().getCompanyName(),
                application.getPlacementDrive() != null ? application.getPlacementDrive().getDriveId() : null,
                application.getPlacementDrive() != null ? application.getPlacementDrive().getTitle() : null,
                application.getStatus(),
                application.getReadinessScoreAtApply(),
                application.getAppliedAt(),
                application.getUpdatedAt(),
                application.getNotes()
        );
    }

    private PlacementDriveResponse mapDriveToResponse(PlacementDrive drive) {
        PlacementDriveResponse response = new PlacementDriveResponse();
        response.setDriveId(drive.getDriveId());
        response.setCompanyId(drive.getCompany().getCompanyId());
        response.setCompanyName(drive.getCompany().getCompanyName());
        response.setTitle(drive.getTitle());
        response.setJobRole(drive.getJobRole());
        response.setDescription(drive.getDescription());
        response.setCompanyExpectations(drive.getCompanyExpectations());
        response.setLocation(drive.getLocation());
        response.setJobType(drive.getJobType());
        response.setStipendRange(drive.getStipendRange());
        response.setMinCgpa(drive.getMinCgpa());
        response.setMinReadinessScore(drive.getMinReadinessScore());
        response.setGraduationYear(drive.getGraduationYear());
        response.setAllowedDepartmentsCsv(drive.getAllowedDepartmentsCsv());
        String requiredSkillsRaw = resolveRequiredSkillsValue(drive);
        response.setRequiredSkills(parseSkills(requiredSkillsRaw));
        response.setRequiredSkillsCsv(requiredSkillsRaw);
        response.setMatchScore(0);
        response.setApplicationDeadline(drive.getApplicationDeadline());
        response.setDriveDate(drive.getDriveDate());
        response.setStatus(drive.getStatus());
        response.setIsPublished(drive.getIsPublished());
        response.setCreatedAt(drive.getCreatedAt());
        response.setUpdatedAt(drive.getUpdatedAt());
        return response;
    }

    private String resolveRequiredSkillsValue(PlacementDrive drive) {
        if (drive.getRequiredSkills() != null && !drive.getRequiredSkills().isBlank()) {
            return drive.getRequiredSkills().trim();
        }
        if (drive.getRequiredSkillsCsv() != null && !drive.getRequiredSkillsCsv().isBlank()) {
            return drive.getRequiredSkillsCsv().trim();
        }
        return null;
    }

    private List<String> parseSkills(String rawSkills) {
        if (rawSkills == null || rawSkills.isBlank()) {
            return Collections.emptyList();
        }

        return Arrays.stream(rawSkills.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toList());
    }

    private int calculateMatchScore(Set<String> normalizedStudentSkills, List<String> requiredSkills) {
        if (requiredSkills.isEmpty()) {
            return 0;
        }

        Set<String> normalizedRequiredSkills = requiredSkills.stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        long matchedCount = normalizedRequiredSkills.stream()
                .filter(normalizedStudentSkills::contains)
                .count();

        double score = (matchedCount * 100.0) / normalizedRequiredSkills.size();
        return (int) Math.round(score);
    }
}
