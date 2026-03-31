package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import org.example.internshiptrainingplacement.dto.ApplicationResponse;
import org.example.internshiptrainingplacement.dto.ApplicationStatusUpdateRequest;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PlacementCellApplicationService {

    private final ApplicationRepository applicationRepository;

    public PlacementCellApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public Page<ApplicationResponse> getApplicationsByDrive(Long driveId, String status, Pageable pageable) {
        if (status != null && !status.isBlank()) {
            ApplicationStatus appStatus = ApplicationStatus.fromValue(status);
            return applicationRepository.findByPlacementDriveDriveIdAndStatus(driveId, appStatus.getValue(), pageable)
                    .map(this::mapToResponse);
        }
        return applicationRepository.findByPlacementDriveDriveId(driveId, pageable)
                .map(this::mapToResponse);
    }

    public ApplicationResponse getApplication(Long id) {
        return applicationRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    public ApplicationResponse updateStatus(Long id, ApplicationStatusUpdateRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        ApplicationStatus currentStatus = ApplicationStatus.fromValue(application.getStatus());
        ApplicationStatus newStatus = ApplicationStatus.fromValue(request.status());

        if (currentStatus == ApplicationStatus.PENDING_MENTOR_APPROVAL) {
            throw new BadRequestException("Application is blocked pending mentor approval");
        }
        if (newStatus == ApplicationStatus.PENDING_MENTOR_APPROVAL
                || newStatus == ApplicationStatus.APPROVED_BY_MENTOR) {
            throw new BadRequestException("Mentor workflow statuses are managed only by mentor approval APIs");
        }

        application.setStatus(newStatus.getValue());

        if (request.notes() != null) {
            application.setNotes(request.notes());
        }
        application.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(applicationRepository.save(application));
    }

    private ApplicationResponse mapToResponse(Application a) {
        return new ApplicationResponse(
                a.getApplicationId(),
                a.getStudent().getStudentId(),
                a.getStudent().getFullName(),
                a.getStudent().getCollegeRollNo(),
                a.getStudent().getDepartment(),
                a.getStudent().getGraduationYear(),
                a.getStudent().getCgpa(),
                a.getCompany().getCompanyId(),
                a.getCompany().getCompanyName(),
                a.getPlacementDrive() != null ? a.getPlacementDrive().getDriveId() : null,
                a.getPlacementDrive() != null ? a.getPlacementDrive().getTitle() : null,
                a.getStatus(),
                a.getReadinessScoreAtApply(),
                a.getAppliedAt(),
                a.getUpdatedAt(),
                a.getNotes()
        );
    }
}
