package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.example.internshiptrainingplacement.dto.ApplicationCreateRequest;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.ApplicationStatusUpdateRequest;
import org.example.internshiptrainingplacement.dto.OpportunityResponse;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.Opportunity;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ConflictException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
import org.example.internshiptrainingplacement.repository.OpportunityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicationService {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> VALID_TRANSITIONS = Map.of(
            ApplicationStatus.APPLIED, Set.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED),
            ApplicationStatus.SHORTLISTED, Set.of(ApplicationStatus.INTERVIEWED, ApplicationStatus.REJECTED),
            ApplicationStatus.INTERVIEWED, Set.of(ApplicationStatus.SELECTED, ApplicationStatus.REJECTED),
            ApplicationStatus.SELECTED, Set.of(),
            ApplicationStatus.REJECTED, Set.of()
    );

    private final AuthenticatedStudentService authenticatedStudentService;
    private final AuthenticatedRecruiterService authenticatedRecruiterService;
    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;
    private final OpportunityRepository opportunityRepository;
    private final ReadinessService readinessService;

    public ApplicationService(AuthenticatedStudentService authenticatedStudentService,
                              AuthenticatedRecruiterService authenticatedRecruiterService,
                              ApplicationRepository applicationRepository,
                              CompanyRepository companyRepository,
                              OpportunityRepository opportunityRepository,
                              ReadinessService readinessService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.authenticatedRecruiterService = authenticatedRecruiterService;
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
        this.opportunityRepository = opportunityRepository;
        this.readinessService = readinessService;
    }

    @Transactional
    public ApplicationResponse apply(ApplicationCreateRequest request) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        Opportunity opportunity = opportunityRepository.findById(request.opportunityId())
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found"));
        Company company = opportunity.getCompany();

        if (applicationRepository.existsByStudentStudentIdAndOpportunityOpportunityId(student.getStudentId(), opportunity.getOpportunityId())) {
            throw new ConflictException("Application already exists for this opportunity");
        }

        BigDecimal studentCgpa = student.getCgpa() != null ? student.getCgpa() : BigDecimal.ZERO;
        BigDecimal minCgpa = opportunity.getMinCgpa() != null ? opportunity.getMinCgpa() : BigDecimal.ZERO;
        if (studentCgpa.compareTo(minCgpa) < 0) {
            throw new BadRequestException("Ineligible: minimum CGPA required is " + minCgpa);
        }

        BigDecimal latestReadiness = readinessService.getLatestTotalScoreForStudent(student.getStudentId());
        BigDecimal minReadiness = opportunity.getMinReadinessScore() != null ? opportunity.getMinReadinessScore() : BigDecimal.ZERO;
        if (latestReadiness.compareTo(minReadiness) < 0) {
            throw new BadRequestException("Ineligible: minimum readiness score required is " + minReadiness);
        }

        Application application = new Application();
        application.setStudent(student);
        application.setCompany(company);
        application.setOpportunity(opportunity);
        application.setStatus(ApplicationStatus.APPLIED.getValue());
        application.setReadinessScoreAtApply(latestReadiness);

        Application saved = applicationRepository.save(application);
        return toResponse(saved);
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

        return toResponse(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<OpportunityResponse> getEligibleOpportunities() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        BigDecimal studentCgpa = student.getCgpa() != null ? student.getCgpa() : BigDecimal.ZERO;
        BigDecimal studentReadiness = readinessService.getLatestTotalScoreForStudent(student.getStudentId());

        return opportunityRepository.findByStatus("OPEN").stream()
                .filter(o -> {
                    BigDecimal minCgpa = o.getMinCgpa() != null ? o.getMinCgpa() : BigDecimal.ZERO;
                    BigDecimal minReadiness = o.getMinReadinessScore() != null ? o.getMinReadinessScore() : BigDecimal.ZERO;
                    return studentCgpa.compareTo(minCgpa) >= 0 && studentReadiness.compareTo(minReadiness) >= 0;
                })
                .map(this::toOpportunityResponse)
                .collect(Collectors.toList());
    }

    private OpportunityResponse toOpportunityResponse(Opportunity o) {
        return new OpportunityResponse(
                o.getOpportunityId(),
                o.getCompany() != null ? o.getCompany().getCompanyId() : null,
                o.getCompany() != null ? o.getCompany().getCompanyName() : null,
                o.getCompany() != null ? o.getCompany().getIndustry() : null,
                o.getCompany() != null ? o.getCompany().getWebsiteUrl() : null,
                o.getTitle(),
                o.getDescription(),
                o.getStipendRange(),
                o.getLocation(),
                o.getIsPpoEligible(),
                o.getMinCgpa(),
                o.getMinReadinessScore(),
                o.getRequiredSkills(),
                o.getStatus(),
                o.getDeadline(),
                o.getCreatedAt()
        );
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
                application.getCompany().getCompanyId(),
                application.getCompany().getCompanyName(),
                application.getOpportunity() != null ? application.getOpportunity().getOpportunityId() : null,
                application.getOpportunity() != null ? application.getOpportunity().getTitle() : null,
                application.getStatus(),
                application.getReadinessScoreAtApply(),
                application.getAppliedAt(),
                application.getUpdatedAt(),
                application.getNotes()
        );
    }
}
