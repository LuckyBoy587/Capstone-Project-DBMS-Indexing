package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import org.example.internshiptrainingplacement.dto.ApplicationCreateRequest;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.ApplicationStatusUpdateRequest;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ConflictException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.CompanyRepository;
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
    private final ReadinessService readinessService;

    public ApplicationService(AuthenticatedStudentService authenticatedStudentService,
                              AuthenticatedRecruiterService authenticatedRecruiterService,
                              ApplicationRepository applicationRepository,
                              CompanyRepository companyRepository,
                              ReadinessService readinessService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.authenticatedRecruiterService = authenticatedRecruiterService;
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
        this.readinessService = readinessService;
    }

    @Transactional
    public ApplicationResponse apply(ApplicationCreateRequest request) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        if (applicationRepository.existsByStudentStudentIdAndCompanyCompanyId(student.getStudentId(), company.getCompanyId())) {
            throw new ConflictException("Application already exists for this company");
        }

        BigDecimal studentCgpa = student.getCgpa() != null ? student.getCgpa() : BigDecimal.ZERO;
        if (studentCgpa.compareTo(company.getMinCgpaRequired()) < 0) {
            throw new BadRequestException("Ineligible: minimum CGPA required is " + company.getMinCgpaRequired());
        }

        BigDecimal latestReadiness = readinessService.getLatestTotalScoreForStudent(student.getStudentId());
        if (latestReadiness.compareTo(company.getMinReadinessScore()) < 0) {
            throw new BadRequestException("Ineligible: minimum readiness score required is " + company.getMinReadinessScore());
        }

        Application application = new Application();
        application.setStudent(student);
        application.setCompany(company);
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
                application.getStatus(),
                application.getReadinessScoreAtApply(),
                application.getAppliedAt(),
                application.getUpdatedAt(),
                application.getNotes()
        );
    }
}
