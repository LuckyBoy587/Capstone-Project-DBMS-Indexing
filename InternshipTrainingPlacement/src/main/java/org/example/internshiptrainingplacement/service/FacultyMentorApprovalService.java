package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.List;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.MentorApprovalUpdateRequest;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationMentorApproval;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.FacultyMentor;
import org.example.internshiptrainingplacement.entity.MentorApprovalDecisionStatus;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationMentorApprovalRepository;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FacultyMentorApprovalService {

    private final AuthenticatedFacultyMentorService authenticatedFacultyMentorService;
    private final ApplicationMentorApprovalRepository applicationMentorApprovalRepository;
    private final ApplicationRepository applicationRepository;

    public FacultyMentorApprovalService(AuthenticatedFacultyMentorService authenticatedFacultyMentorService,
                                        ApplicationMentorApprovalRepository applicationMentorApprovalRepository,
                                        ApplicationRepository applicationRepository) {
        this.authenticatedFacultyMentorService = authenticatedFacultyMentorService;
        this.applicationMentorApprovalRepository = applicationMentorApprovalRepository;
        this.applicationRepository = applicationRepository;
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getPendingApprovals() {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        return applicationMentorApprovalRepository.findApprovalsByMentorAndDecisionAndApplicationStatus(
                        mentor.getMentorId(),
                        MentorApprovalDecisionStatus.PENDING.getValue(),
                        ApplicationStatus.PENDING_MENTOR_APPROVAL.getValue())
                .stream()
                .map(ApplicationMentorApproval::getApplication)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApprovalDetail(Long applicationId) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        ApplicationMentorApproval approval = applicationMentorApprovalRepository
                .findByApplicationApplicationIdAndMentorMentorId(applicationId, mentor.getMentorId())
                .orElseThrow(() -> new ResourceNotFoundException("Approval not found"));
        return toResponse(approval.getApplication());
    }

    public ApplicationResponse updateApproval(Long applicationId, MentorApprovalUpdateRequest request) {
        FacultyMentor mentor = authenticatedFacultyMentorService.getAuthenticatedMentor();
        ApplicationMentorApproval approval = applicationMentorApprovalRepository
                .findByApplicationApplicationIdAndMentorMentorId(applicationId, mentor.getMentorId())
                .orElseThrow(() -> new ResourceNotFoundException("Approval not found"));

        Application application = approval.getApplication();
        ApplicationStatus currentStatus = ApplicationStatus.fromValue(application.getStatus());
        if (currentStatus != ApplicationStatus.PENDING_MENTOR_APPROVAL) {
            throw new BadRequestException("Application is not awaiting mentor approval");
        }

        MentorApprovalDecisionStatus decision = parseDecision(request.decision());
        String remarks = request.remarks() != null ? request.remarks().trim() : null;

        if (decision == MentorApprovalDecisionStatus.REJECTED && (remarks == null || remarks.isBlank())) {
            throw new BadRequestException("Remarks are required when rejecting an application");
        }

        LocalDateTime now = LocalDateTime.now();
        approval.setDecisionStatus(decision.getValue());
        approval.setRemarks((remarks == null || remarks.isBlank()) ? null : remarks);
        approval.setDecidedAt(now);

        if (decision == MentorApprovalDecisionStatus.APPROVED) {
            application.setStatus(ApplicationStatus.APPROVED_BY_MENTOR.getValue());
        } else {
            application.setStatus(ApplicationStatus.REJECTED.getValue());
        }

        if (decision == MentorApprovalDecisionStatus.REJECTED && remarks != null && !remarks.isBlank()) {
            String existingNotes = application.getNotes();
            if (existingNotes == null || existingNotes.isBlank()) {
                application.setNotes(remarks);
            } else {
                application.setNotes(existingNotes + System.lineSeparator() + remarks);
            }
        }
        application.setUpdatedAt(now);

        applicationRepository.save(application);
        applicationMentorApprovalRepository.save(approval);
        return toResponse(application);
    }

    private MentorApprovalDecisionStatus parseDecision(String decisionValue) {
        if (decisionValue == null || decisionValue.isBlank()) {
            throw new BadRequestException("Decision is required");
        }
        String normalized = decisionValue.trim().toLowerCase();
        return switch (normalized) {
            case "approve", "approved" -> MentorApprovalDecisionStatus.APPROVED;
            case "reject", "rejected" -> MentorApprovalDecisionStatus.REJECTED;
            default -> throw new BadRequestException("Unsupported decision: " + decisionValue);
        };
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
}
