package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.example.internshiptrainingplacement.dto.RoundProgressResponse;
import org.example.internshiptrainingplacement.dto.ApplicationRoundProgressBundleResponse;
import org.example.internshiptrainingplacement.dto.RoundProgressUpdateRequest;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.DriveRound;
import org.example.internshiptrainingplacement.entity.RoundProgressStatus;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRoundProgressRepository;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.DriveRoundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ApplicationRoundProgressService {

    private final ApplicationRepository applicationRepository;
    private final DriveRoundRepository driveRoundRepository;
    private final ApplicationRoundProgressRepository progressRepository;
    private final AuthenticatedStudentService authenticatedStudentService;

    public ApplicationRoundProgressService(ApplicationRepository applicationRepository,
                                           DriveRoundRepository driveRoundRepository,
                                           ApplicationRoundProgressRepository progressRepository,
                                           AuthenticatedStudentService authenticatedStudentService) {
        this.applicationRepository = applicationRepository;
        this.driveRoundRepository = driveRoundRepository;
        this.progressRepository = progressRepository;
        this.authenticatedStudentService = authenticatedStudentService;
    }

    @Transactional(readOnly = true)
    public List<RoundProgressResponse> getMyApplicationRoundProgress(Long applicationId) {
        long studentId = authenticatedStudentService.getAuthenticatedStudent().getStudentId();
        Application application = applicationRepository.findByApplicationIdAndStudentStudentId(applicationId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        return buildRoundTimelineForApplication(application);
    }

    @Transactional(readOnly = true)
    public List<RoundProgressResponse> getApplicationRoundProgress(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        return buildRoundTimelineForApplication(application);
    }

        @Transactional(readOnly = true)
        public List<ApplicationRoundProgressBundleResponse> getDriveRoundProgress(Long driveId) {
        List<Application> applications = applicationRepository.findByPlacementDriveDriveIdOrderByAppliedAtDesc(driveId);
        return applications.stream()
            .map(application -> new ApplicationRoundProgressBundleResponse(
                new org.example.internshiptrainingplacement.dto.ApplicationResponse(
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
                ),
                progressRepository.findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(application.getApplicationId())
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList())
            ))
            .toList();
        }

    public RoundProgressResponse updateRoundProgress(Long applicationId, Long roundId, RoundProgressUpdateRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        ApplicationStatus applicationStatus = ApplicationStatus.fromValue(application.getStatus());
        if (applicationStatus == ApplicationStatus.PENDING_MENTOR_APPROVAL) {
            throw new BadRequestException("Cannot update round progress before mentor approval");
        }

        DriveRound round = driveRoundRepository.findById(roundId)
                .orElseThrow(() -> new ResourceNotFoundException("Round not found"));

        if (application.getPlacementDrive() == null || !application.getPlacementDrive().getDriveId().equals(round.getDrive().getDriveId())) {
            throw new BadRequestException("Round does not belong to the selected application drive");
        }

        ApplicationRoundProgress progress = progressRepository
                .findByApplicationApplicationIdAndRoundRoundId(applicationId, roundId)
                .orElseGet(() -> {
                    ApplicationRoundProgress newProgress = new ApplicationRoundProgress();
                    newProgress.setApplication(application);
                    newProgress.setRound(round);
                    return newProgress;
                });

        RoundProgressStatus status = RoundProgressStatus.fromValue(request.status());
        progress.setStatus(status.getValue());
        if (request.notes() != null) {
            progress.setNotes(request.notes().trim());
        }
        progress.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(progressRepository.save(progress));
    }

    private RoundProgressResponse mapToResponse(ApplicationRoundProgress progress) {
        return new RoundProgressResponse(
                progress.getProgressId(),
                progress.getApplication().getApplicationId(),
                progress.getRound().getRoundId(),
                progress.getRound().getRoundName(),
                progress.getRound().getRoundType(),
                progress.getRound().getRoundOrder(),
                progress.getRound().getScheduledAt(),
                progress.getStatus(),
                progress.getNotes(),
                progress.getCreatedAt(),
                progress.getUpdatedAt()
        );
    }

    private List<RoundProgressResponse> buildRoundTimelineForApplication(Application application) {
        if (application.getPlacementDrive() == null) {
            return List.of();
        }

        List<DriveRound> driveRounds = driveRoundRepository
                .findByDriveDriveIdOrderByRoundOrderAsc(application.getPlacementDrive().getDriveId());

        Map<Long, ApplicationRoundProgress> progressByRoundId = new HashMap<>();
        progressRepository.findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(application.getApplicationId())
                .forEach(progress -> progressByRoundId.put(progress.getRound().getRoundId(), progress));

        return driveRounds.stream()
                .map(round -> {
                    ApplicationRoundProgress progress = progressByRoundId.get(round.getRoundId());
                    if (progress == null) {
                        return new RoundProgressResponse(
                                null,
                                application.getApplicationId(),
                                round.getRoundId(),
                                round.getRoundName(),
                                round.getRoundType(),
                                round.getRoundOrder(),
                                round.getScheduledAt(),
                                RoundProgressStatus.IN_REVIEW.getValue(),
                                null,
                                null,
                                null
                        );
                    }
                    return mapToResponse(progress);
                })
                .toList();
    }
}