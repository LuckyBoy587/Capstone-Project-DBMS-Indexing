package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.List;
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
import org.example.internshiptrainingplacement.exception.ConflictException;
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

        DriveRound round = driveRoundRepository.findById(roundId)
                .orElseThrow(() -> new ResourceNotFoundException("Round not found"));

        if (application.getPlacementDrive() == null || !application.getPlacementDrive().getDriveId().equals(round.getDrive().getDriveId())) {
            throw new BadRequestException("Round does not belong to the selected application drive");
        }

        Integer roundNumber = round.getRoundOrder();
        if (roundNumber == null || roundNumber < 1) {
            throw new BadRequestException("Round sequence number must be at least 1");
        }

        RoundProgressStatus requestedStatus = parseRoundProgressStatus(request.status());

        ApplicationRoundProgress progress = progressRepository
                .findByApplicationApplicationIdAndRoundRoundId(applicationId, roundId)
                .orElseGet(() -> createRoundEntryProgress(application, round, roundNumber));

        boolean isNewRoundEntry = progress.getProgressId() == null;
        progress.setStatus(isNewRoundEntry
                ? RoundProgressStatus.IN_REVIEW.getValue()
                : requestedStatus.getValue());
        if (request.notes() != null) {
            progress.setNotes(request.notes().trim());
        }
        progress.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(progressRepository.save(progress));
    }

    private ApplicationRoundProgress createRoundEntryProgress(Application application, DriveRound round, Integer roundNumber) {
        Long applicationId = application.getApplicationId();

        if (roundNumber == 1) {
            ApplicationStatus applicationStatus = parseApplicationStatus(application.getStatus());
            if (applicationStatus != ApplicationStatus.APPROVED_BY_MENTOR) {
                throw new ConflictException(
                        "Only mentor-approved applications can be added to rounds. Current status: "
                                + application.getStatus()
                );
            }

            if (progressRepository.existsByApplicationApplicationId(applicationId)) {
                throw new ConflictException("Student is already assigned to Round 1");
            }
        } else {
            ApplicationRoundProgress previousRoundProgress = progressRepository
                    .findByApplicationApplicationIdAndRoundRoundOrder(applicationId, roundNumber - 1)
                    .orElseThrow(() -> new BadRequestException("Student has not participated in the previous round"));

            RoundProgressStatus previousStatus = parseRoundProgressStatus(previousRoundProgress.getStatus());
            if (previousStatus != RoundProgressStatus.CLEARED) {
                throw new ConflictException("Student did not clear the previous round");
            }
        }

        ApplicationRoundProgress progress = new ApplicationRoundProgress();
        progress.setApplication(application);
        progress.setRound(round);
        progress.setStatus(RoundProgressStatus.IN_REVIEW.getValue());
        return progress;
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
        return progressRepository
                .findByApplicationApplicationIdOrderByRoundRoundOrderAscRoundRoundIdAsc(application.getApplicationId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ApplicationStatus parseApplicationStatus(String value) {
        try {
            return ApplicationStatus.fromValue(value);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unsupported application status: " + value);
        }
    }

    private RoundProgressStatus parseRoundProgressStatus(String value) {
        try {
            return RoundProgressStatus.fromValue(value);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unsupported round progress status: " + value);
        }
    }
}