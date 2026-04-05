package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.example.internshiptrainingplacement.dto.ApplicationTimelineResponse;
import org.example.internshiptrainingplacement.dto.BulkShortlistRequest;
import org.example.internshiptrainingplacement.dto.BulkShortlistResponse;
import org.example.internshiptrainingplacement.dto.RoundProgressResponse;
import org.example.internshiptrainingplacement.dto.ApplicationRoundProgressBundleResponse;
import org.example.internshiptrainingplacement.dto.RoundProgressUpdateRequest;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.DriveRound;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.example.internshiptrainingplacement.entity.RoundProgressStatus;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ConflictException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRoundProgressRepository;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.DriveRoundRepository;
import org.example.internshiptrainingplacement.repository.PlacementDriveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ApplicationRoundProgressService {

    private final ApplicationRepository applicationRepository;
    private final DriveRoundRepository driveRoundRepository;
    private final ApplicationRoundProgressRepository progressRepository;
    private final AuthenticatedStudentService authenticatedStudentService;
    private final PlacementDriveRepository driveRepository;

    public ApplicationRoundProgressService(ApplicationRepository applicationRepository,
                                           DriveRoundRepository driveRoundRepository,
                                           ApplicationRoundProgressRepository progressRepository,
                                           AuthenticatedStudentService authenticatedStudentService,
                                           PlacementDriveRepository driveRepository) {
        this.applicationRepository = applicationRepository;
        this.driveRoundRepository = driveRoundRepository;
        this.progressRepository = progressRepository;
        this.authenticatedStudentService = authenticatedStudentService;
        this.driveRepository = driveRepository;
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

    public BulkShortlistResponse bulkShortlistAndAdvance(Long driveId, Long currentRoundId, BulkShortlistRequest request) {
        DriveRound currentRound = driveRoundRepository.findById(currentRoundId)
                .orElseThrow(() -> new ResourceNotFoundException("Round not found"));

        if (!currentRound.getDrive().getDriveId().equals(driveId)) {
            throw new BadRequestException("Round does not belong to the specified drive");
        }

        Optional<DriveRound> nextRoundOpt = driveRoundRepository
                .findByDriveDriveIdAndRoundOrder(driveId, currentRound.getRoundOrder() + 1);
        boolean isFinalRound = nextRoundOpt.isEmpty();

        Set<Long> shortlistedIds = new HashSet<>(request.shortlistedApplicationIds());

        // Derive rejected IDs if not provided: all current-round participants not in shortlisted
        Set<Long> rejectedIds;
        if (request.rejectedApplicationIds() != null && !request.rejectedApplicationIds().isEmpty()) {
            rejectedIds = new HashSet<>(request.rejectedApplicationIds());
        } else {
            List<ApplicationRoundProgress> allInRound = progressRepository.findByRoundRoundId(currentRoundId);
            rejectedIds = allInRound.stream()
                    .map(p -> p.getApplication().getApplicationId())
                    .filter(id -> !shortlistedIds.contains(id))
                    .collect(Collectors.toSet());
        }

        // Validate no overlap
        Set<Long> overlap = new HashSet<>(shortlistedIds);
        overlap.retainAll(rejectedIds);
        if (!overlap.isEmpty()) {
            throw new BadRequestException("Application IDs cannot be in both shortlisted and rejected lists: " + overlap);
        }

        List<Long> allIds = new ArrayList<>(shortlistedIds);
        allIds.addAll(rejectedIds);
        List<Application> applications = applicationRepository.findAllById(allIds);
        Map<Long, Application> appMap = applications.stream()
                .collect(Collectors.toMap(Application::getApplicationId, Function.identity()));

        // Validate all applications exist and belong to drive
        for (Long id : allIds) {
            Application app = appMap.get(id);
            if (app == null) {
                throw new ResourceNotFoundException("Application not found: " + id);
            }
            if (app.getPlacementDrive() == null || !app.getPlacementDrive().getDriveId().equals(driveId)) {
                throw new BadRequestException("Application " + id + " does not belong to drive " + driveId);
            }
            ApplicationStatus status = ApplicationStatus.fromValue(app.getStatus());
            if (status.isTerminal()) {
                throw new ConflictException("Application " + id + " is in terminal state: " + app.getStatus());
            }
        }

        // Fetch existing progress rows for current round
        Map<Long, ApplicationRoundProgress> existingProgress = progressRepository
                .findByApplicationIdsAndRoundId(allIds, currentRoundId)
                .stream()
                .collect(Collectors.toMap(p -> p.getApplication().getApplicationId(), Function.identity()));

        LocalDateTime now = LocalDateTime.now();
        String notes = request.notes();
        List<Long> advancedIds = new ArrayList<>();
        List<Long> finalRejectedIds = new ArrayList<>();

        // Process shortlisted applications
        for (Long appId : shortlistedIds) {
            Application app = appMap.get(appId);
            ApplicationRoundProgress progress = existingProgress.get(appId);
            if (progress == null) {
                throw new BadRequestException("No progress entry found for application " + appId + " in round " + currentRoundId);
            }

            progress.setStatus(RoundProgressStatus.CLEARED.getValue());
            if (notes != null) {
                progress.setNotes(notes);
            }
            progress.setUpdatedAt(now);
            progressRepository.save(progress);

            if (isFinalRound) {
                app.setStatus(ApplicationStatus.PLACED.getValue());
                app.setCurrentRound(currentRound);
            } else {
                DriveRound nextRound = nextRoundOpt.get();
                // Create next round progress
                ApplicationRoundProgress nextProgress = new ApplicationRoundProgress();
                nextProgress.setApplication(app);
                nextProgress.setRound(nextRound);
                nextProgress.setStatus(RoundProgressStatus.PENDING.getValue());
                progressRepository.save(nextProgress);

                app.setStatus(ApplicationStatus.IN_PROGRESS.getValue());
                app.setCurrentRound(nextRound);
            }
            app.setUpdatedAt(now);
            applicationRepository.save(app);
            advancedIds.add(appId);
        }

        // Process rejected applications
        for (Long appId : rejectedIds) {
            Application app = appMap.get(appId);
            ApplicationRoundProgress progress = existingProgress.get(appId);
            if (progress == null) {
                throw new BadRequestException("No progress entry found for application " + appId + " in round " + currentRoundId);
            }

            progress.setStatus(RoundProgressStatus.FAILED.getValue());
            if (notes != null) {
                progress.setNotes(notes);
            }
            progress.setUpdatedAt(now);
            progressRepository.save(progress);

            app.setStatus(ApplicationStatus.REJECTED.getValue());
            app.setCurrentRound(currentRound);
            app.setUpdatedAt(now);
            applicationRepository.save(app);
            finalRejectedIds.add(appId);
        }

        if (isFinalRound) {
            PlacementDrive drive = currentRound.getDrive();
            drive.setStatus(DriveStatus.COMPLETED);
            drive.setUpdatedAt(now);
            driveRepository.save(drive);
        }

        return new BulkShortlistResponse(
                driveId,
                currentRoundId,
                isFinalRound ? null : nextRoundOpt.get().getRoundId(),
                advancedIds.size(),
                finalRejectedIds.size(),
                advancedIds,
                finalRejectedIds
        );
    }

    @Transactional(readOnly = true)
    public ApplicationTimelineResponse getApplicationTimeline(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        return buildTimeline(application);
    }

    @Transactional(readOnly = true)
    public ApplicationTimelineResponse getMyApplicationTimeline(Long applicationId) {
        long studentId = authenticatedStudentService.getAuthenticatedStudent().getStudentId();
        Application application = applicationRepository.findByApplicationIdAndStudentStudentId(applicationId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        return buildTimeline(application);
    }

    public void initializeFirstRoundProgress(Application application) {
        if (application.getPlacementDrive() == null) {
            throw new BadRequestException("Application must be linked to a placement drive");
        }
        Long driveId = application.getPlacementDrive().getDriveId();
        DriveRound firstRound = driveRoundRepository.findFirstByDriveDriveIdOrderByRoundOrderAsc(driveId)
                .orElse(null);

        // If drive has no rounds yet, skip initialization (rounds created later)
        if (firstRound == null) {
            return;
        }

        if (progressRepository.findByApplicationApplicationIdAndRoundRoundId(
                application.getApplicationId(), firstRound.getRoundId()).isPresent()) {
            return; // Already initialized
        }

        ApplicationRoundProgress progress = new ApplicationRoundProgress();
        progress.setApplication(application);
        progress.setRound(firstRound);
        progress.setStatus(RoundProgressStatus.PENDING.getValue());
        progressRepository.save(progress);

        application.setCurrentRound(firstRound);
        applicationRepository.save(application);
    }

    private ApplicationTimelineResponse buildTimeline(Application application) {
        List<RoundProgressResponse> rounds = buildRoundTimelineForApplication(application);
        return new ApplicationTimelineResponse(
                application.getApplicationId(),
                application.getPlacementDrive() != null ? application.getPlacementDrive().getDriveId() : null,
                application.getPlacementDrive() != null ? application.getPlacementDrive().getTitle() : null,
                application.getStatus(),
                application.getCurrentRound() != null ? application.getCurrentRound().getRoundId() : null,
                rounds
        );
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