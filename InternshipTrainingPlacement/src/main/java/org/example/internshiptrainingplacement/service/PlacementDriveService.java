package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;
import org.example.internshiptrainingplacement.dto.PlacementDriveCreateRequest;
import org.example.internshiptrainingplacement.dto.PlacementDriveResponse;
import org.example.internshiptrainingplacement.dto.DriveRoundCreateRequest;
import org.example.internshiptrainingplacement.dto.DriveRoundResponse;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.DriveRound;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.example.internshiptrainingplacement.entity.PlacementCellUser;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.RoundProgressStatus;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ConflictException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRoundProgressRepository;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.example.internshiptrainingplacement.repository.DriveRoundRepository;
import org.example.internshiptrainingplacement.repository.PlacementDriveRepository;
import org.example.internshiptrainingplacement.repository.PlacementCellUserRepository;
import org.example.internshiptrainingplacement.entity.JobVector;
import org.example.internshiptrainingplacement.repository.JobVectorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PlacementDriveService {

    private static final Logger log = LoggerFactory.getLogger(PlacementDriveService.class);

    private final PlacementDriveRepository driveRepository;
    private final DriveRoundRepository roundRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationRoundProgressRepository progressRepository;
    private final CompanyRepository companyRepository;
    private final PlacementCellUserRepository userRepository;
    private final DepartmentCatalogService departmentCatalogService;
    private final JobVectorRepository jobVectorRepository;
    private final EmbeddingService embeddingService;

    public PlacementDriveService(PlacementDriveRepository driveRepository,
                                DriveRoundRepository roundRepository,
                                ApplicationRepository applicationRepository,
                                ApplicationRoundProgressRepository progressRepository,
                                CompanyRepository companyRepository,
                                PlacementCellUserRepository userRepository,
                                DepartmentCatalogService departmentCatalogService,
                                JobVectorRepository jobVectorRepository,
                                EmbeddingService embeddingService) {
        this.driveRepository = driveRepository;
        this.roundRepository = roundRepository;
        this.applicationRepository = applicationRepository;
        this.progressRepository = progressRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.departmentCatalogService = departmentCatalogService;
        this.jobVectorRepository = jobVectorRepository;
        this.embeddingService = embeddingService;
    }

    public PlacementDriveResponse createDrive(PlacementDriveCreateRequest request, String userEmail) {
        PlacementCellUser user = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Placement cell user not found"));

        Company company = null;
        if (request.getCompanyName() != null && !request.getCompanyName().trim().isEmpty()) {
            String companyName = request.getCompanyName().trim();
            company = companyRepository.findByCompanyNameIgnoreCase(companyName)
                    .orElseGet(() -> {
                        Company newCompany = new Company();
                        newCompany.setCompanyName(companyName);
                        newCompany.setIndustry("Technology");
                        newCompany.setRecruiterEmail("");
                        newCompany.setCreatedAt(LocalDateTime.now());
                        return companyRepository.save(newCompany);
                    });
        } else if (request.getCompanyId() != null) {
            company = companyRepository.findById(request.getCompanyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        } else {
            throw new BadRequestException("Company name is required");
        }

        PlacementDrive drive = new PlacementDrive();
        drive.setCompany(company);
        drive.setCreatedBy(user);
        drive.setTitle(request.getTitle());
        drive.setJobRole(request.getJobRole());
        drive.setDescription(request.getDescription());
        drive.setCompanyExpectations(request.getCompanyExpectations());
        drive.setLocation(request.getLocation());
        drive.setJobType(request.getJobType());
        drive.setStipendRange(request.getStipendRange());
        drive.setMinCgpa(request.getMinCgpa());
        drive.setMinReadinessScore(request.getMinReadinessScore());
        drive.setGraduationYear(request.getGraduationYear());
        drive.setAllowedDepartmentsCsv(normalizeAllowedDepartmentsCsv(request.getAllowedDepartmentsCsv()));
        String requiredSkillsValue = resolveRequiredSkills(request);
        drive.setRequiredSkills(requiredSkillsValue);
        drive.setRequiredSkillsCsv(requiredSkillsValue);
        drive.setApplicationDeadline(request.getApplicationDeadline());
        drive.setDriveDate(request.getDriveDate());
        drive.setMentorApprovalRequired(true);
        drive.setStatus(DriveStatus.DRAFT);
        drive.setIsPublished(false);

        PlacementDrive saved = driveRepository.save(drive);
        syncJobVector(saved);
        return mapToResponse(saved);
    }

    public PlacementDriveResponse updateDrive(Long driveId, PlacementDriveCreateRequest request) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found"));

        if (drive.getStatus() == DriveStatus.CLOSED || drive.getStatus() == DriveStatus.CANCELLED) {
            throw new IllegalStateException("Cannot update closed or cancelled drive");
        }

        if (request.getCompanyName() != null && !request.getCompanyName().trim().isEmpty()) {
            String companyName = request.getCompanyName().trim();
            Company company = companyRepository.findByCompanyNameIgnoreCase(companyName)
                    .orElseGet(() -> {
                        Company newCompany = new Company();
                        newCompany.setCompanyName(companyName);
                        newCompany.setIndustry("Technology");
                        newCompany.setRecruiterEmail("");
                        newCompany.setCreatedAt(LocalDateTime.now());
                        return companyRepository.save(newCompany);
                    });
            drive.setCompany(company);
        } else if (request.getCompanyId() != null) {
            Company company = companyRepository.findById(request.getCompanyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
            drive.setCompany(company);
        }

        drive.setTitle(request.getTitle());
        drive.setJobRole(request.getJobRole());
        drive.setDescription(request.getDescription());
        drive.setCompanyExpectations(request.getCompanyExpectations());
        drive.setLocation(request.getLocation());
        drive.setJobType(request.getJobType());
        drive.setStipendRange(request.getStipendRange());
        drive.setMinCgpa(request.getMinCgpa());
        drive.setMinReadinessScore(request.getMinReadinessScore());
        drive.setGraduationYear(request.getGraduationYear());
        drive.setAllowedDepartmentsCsv(normalizeAllowedDepartmentsCsv(request.getAllowedDepartmentsCsv()));
        String requiredSkillsValue = resolveRequiredSkills(request);
        drive.setRequiredSkills(requiredSkillsValue);
        drive.setRequiredSkillsCsv(requiredSkillsValue);
        drive.setApplicationDeadline(request.getApplicationDeadline());
        drive.setDriveDate(request.getDriveDate());
        drive.setMentorApprovalRequired(true);
        drive.setUpdatedAt(LocalDateTime.now());

        PlacementDrive saved = driveRepository.save(drive);
        syncJobVector(saved);
        return mapToResponse(saved);
    }

    public PlacementDriveResponse publishDrive(Long driveId) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found"));
        drive.setIsPublished(true);
        drive.setStatus(DriveStatus.PUBLISHED);
        drive.setUpdatedAt(LocalDateTime.now());
        PlacementDrive saved = driveRepository.save(drive);
        syncJobVector(saved);
        return mapToResponse(saved);
    }

    private void syncJobVector(PlacementDrive drive) {
        String seperator = " | ";
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("Job Title: ").append(drive.getTitle() != null ? drive.getTitle() : "").append(seperator);
            sb.append("Role: ").append(drive.getJobRole() != null ? drive.getJobRole() : "").append(seperator);
            if (drive.getDescription() != null) {
                sb.append("Description: ").append(drive.getDescription()).append(seperator);
            }
            if (drive.getCompanyExpectations() != null) {
                sb.append("Expectations: ").append(drive.getCompanyExpectations()).append(seperator);
            }
            if (drive.getRequiredSkillsCsv() != null) {
                sb.append("Required Skills: ").append(drive.getRequiredSkillsCsv()).append(seperator);
            }
            if (drive.getAllowedDepartmentsCsv() != null) {
                sb.append("Allowed Departments: ").append(drive.getAllowedDepartmentsCsv()).append(seperator);
            }

            String embeddingText = sb.toString().trim();
            if (!embeddingText.isEmpty()) {
                float[] embedding = embeddingService.generateEmbedding(embeddingText);
                JobVector jobVector = jobVectorRepository.findById(drive.getDriveId())
                        .orElseGet(() -> new JobVector(drive, embeddingText, embedding));
                jobVector.setEmbeddingText(embeddingText);
                jobVector.setEmbedding(embedding);
                jobVector.setUpdatedAt(LocalDateTime.now());
                jobVectorRepository.save(jobVector);
                log.info("[PlacementDriveService] Successfully generated and stored JobVector for driveId={}", drive.getDriveId());
            }
        } catch (Exception e) {
            log.error("[PlacementDriveService] Failed to generate/store JobVector for driveId={}: {}", drive.getDriveId(), e.getMessage());
        }
    }

    public PlacementDriveResponse closeDrive(Long driveId) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found"));
        drive.setStatus(DriveStatus.CLOSED);
        drive.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(driveRepository.save(drive));
    }

    public PlacementDriveResponse cancelDrive(Long driveId) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found"));
        drive.setStatus(DriveStatus.CANCELLED);
        drive.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(driveRepository.save(drive));
    }

    public Page<PlacementDriveResponse> getAllDrives(DriveStatus status, Long companyId, Pageable pageable) {
        if (status != null) {
            return driveRepository.findByStatus(status, pageable).map(this::mapToResponse);
        }
        if (companyId != null) {
            return driveRepository.findByCompanyCompanyId(companyId, pageable).map(this::mapToResponse);
        }
        return driveRepository.findAll(pageable).map(this::mapToResponse);
    }

    public PlacementDriveResponse getDrive(Long driveId) {
        return mapToResponse(driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found")));
    }

    // Rounds
    public DriveRoundResponse addRound(Long driveId, DriveRoundCreateRequest request) {
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found"));

        long existingRoundCount = roundRepository.countByDriveDriveId(driveId);
        boolean isFirstRound = existingRoundCount == 0;

        if (isFirstRound) {
            if (drive.getStatus() != DriveStatus.PUBLISHED) {
                throw new ConflictException("Drive must be published before starting rounds");
            }
            drive.setStatus(DriveStatus.IN_PROGRESS);
            drive.setUpdatedAt(LocalDateTime.now());
            applicationRepository.bulkRejectPendingForDrive(driveId);
        }

        DriveRound round = new DriveRound();
        round.setDrive(drive);
        round.setRoundName(request.getRoundName());
        round.setRoundType(request.getRoundType());
        if (request.getRoundOrder() == null || request.getRoundOrder() < 1) {
            round.setRoundOrder((int) existingRoundCount + 1);
        } else {
            round.setRoundOrder(request.getRoundOrder());
        }
        round.setScheduledAt(request.getScheduledAt());
        round.setVenueOrLink(request.getVenueOrLink());
        round.setInstructions(request.getInstructions());

        DriveRound savedRound = roundRepository.save(round);

        if (isFirstRound) {
            initializeFirstRoundProgress(driveId, savedRound);
        }

        return mapRoundToResponse(savedRound);
    }

    public List<DriveRoundResponse> getRounds(Long driveId) {
        return roundRepository.findByDriveDriveIdOrderByRoundOrderAsc(driveId)
                .stream().map(this::mapRoundToResponse).collect(Collectors.toList());
    }

    private PlacementDriveResponse mapToResponse(PlacementDrive drive) {
        PlacementDriveResponse response = new PlacementDriveResponse();
        response.setDriveId(drive.getDriveId());
        response.setCompanyId(drive.getCompanyId());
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
        String requiredSkillsValue = drive.getRequiredSkills();
        if (requiredSkillsValue == null || requiredSkillsValue.isBlank()) {
            requiredSkillsValue = drive.getRequiredSkillsCsv();
        }
        response.setRequiredSkills(parseSkills(requiredSkillsValue));
        response.setRequiredSkillsCsv(requiredSkillsValue);
        response.setMatchScore(0);
        response.setApplicationDeadline(drive.getApplicationDeadline());
        response.setDriveDate(drive.getDriveDate());
        response.setStatus(drive.getStatus());
        response.setIsPublished(drive.getIsPublished());
        response.setMentorApprovalRequired(true);
        response.setCreatedAt(drive.getCreatedAt());
        response.setUpdatedAt(drive.getUpdatedAt());
        return response;
    }

    private DriveRoundResponse mapRoundToResponse(DriveRound round) {
        DriveRoundResponse response = new DriveRoundResponse();
        response.setRoundId(round.getRoundId());
        response.setDriveId(round.getDrive().getDriveId());
        response.setRoundName(round.getRoundName());
        response.setRoundType(round.getRoundType());
        response.setRoundOrder(round.getRoundOrder());
        response.setScheduledAt(round.getScheduledAt());
        response.setVenueOrLink(round.getVenueOrLink());
        response.setInstructions(round.getInstructions());
        return response;
    }

    private String resolveRequiredSkills(PlacementDriveCreateRequest request) {
        if (request.getRequiredSkills() != null && !request.getRequiredSkills().isBlank()) {
            return request.getRequiredSkills().trim();
        }
        if (request.getRequiredSkillsCsv() != null && !request.getRequiredSkillsCsv().isBlank()) {
            return request.getRequiredSkillsCsv().trim();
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

    private String normalizeAllowedDepartmentsCsv(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }

        LinkedHashSet<String> normalized = Arrays.stream(rawValue.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .map(value -> departmentCatalogService.normalizeToCode(value)
                .orElseThrow(() -> new BadRequestException(
                        "Invalid department in drive: " + value
                                + ". Please use a valid department code from the department catalog, "
                                + "or contact support if this department should be available.")))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (normalized.isEmpty()) {
            return null;
        }
        return String.join(", ", normalized);
    }

    private void initializeFirstRoundProgress(Long driveId, DriveRound firstRound) {
        List<Application> applications = applicationRepository.findByPlacementDriveDriveIdOrderByAppliedAtDesc(driveId);
        LocalDateTime now = LocalDateTime.now();

        for (Application application : applications) {
            if (!isEligibleForFirstRound(application)) {
                continue;
            }

            boolean alreadyExists = progressRepository
                    .findByApplicationApplicationIdAndRoundRoundId(application.getApplicationId(), firstRound.getRoundId())
                    .isPresent();
            if (alreadyExists) {
                continue;
            }

            ApplicationRoundProgress progress = new ApplicationRoundProgress();
            progress.setApplication(application);
            progress.setRound(firstRound);
            progress.setStatus(RoundProgressStatus.PENDING.getValue());
            progressRepository.save(progress);

            if (application.getCurrentRound() == null) {
                application.setCurrentRound(firstRound);
                application.setUpdatedAt(now);
                applicationRepository.save(application);
            }
        }
    }

    private boolean isEligibleForFirstRound(Application application) {
        if (application.getStatus() == null || application.getStatus().isBlank()) {
            return false;
        }

        ApplicationStatus status;
        try {
            status = ApplicationStatus.fromValue(application.getStatus());
        } catch (IllegalArgumentException ex) {
            return false;
        }

        return status == ApplicationStatus.APPROVED_BY_MENTOR;
    }
}
