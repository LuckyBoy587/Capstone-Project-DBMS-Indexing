package org.example.internshiptrainingplacement.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.dto.BulkShortlistRequest;
import org.example.internshiptrainingplacement.dto.BulkShortlistResponse;
import org.example.internshiptrainingplacement.entity.Application;
import org.example.internshiptrainingplacement.entity.ApplicationRoundProgress;
import org.example.internshiptrainingplacement.entity.ApplicationStatus;
import org.example.internshiptrainingplacement.entity.Company;
import org.example.internshiptrainingplacement.entity.DriveRound;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.example.internshiptrainingplacement.entity.RoundProgressStatus;
import org.example.internshiptrainingplacement.entity.RoundType;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ConflictException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.ApplicationRepository;
import org.example.internshiptrainingplacement.repository.ApplicationRoundProgressRepository;
import org.example.internshiptrainingplacement.repository.DriveRoundRepository;
import org.example.internshiptrainingplacement.repository.PlacementDriveRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationRoundProgressServiceTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private DriveRoundRepository driveRoundRepository;
    @Mock private ApplicationRoundProgressRepository progressRepository;
    @Mock private AuthenticatedStudentService authenticatedStudentService;
    @Mock private PlacementDriveRepository driveRepository;

    @InjectMocks
    private ApplicationRoundProgressService service;

    private PlacementDrive drive;
    private DriveRound round1;
    private DriveRound round2;
    private Company company;

    @BeforeEach
    void setUp() {
        company = new Company();
        company.setCompanyId(1L);

        drive = new PlacementDrive();
        drive.setDriveId(10L);
        drive.setCompany(company);
        drive.setTitle("Test Drive");

        round1 = new DriveRound();
        round1.setRoundId(100L);
        round1.setDrive(drive);
        round1.setRoundOrder(1);
        round1.setRoundName("Aptitude");
        round1.setRoundType(RoundType.APTITUDE);

        round2 = new DriveRound();
        round2.setRoundId(101L);
        round2.setDrive(drive);
        round2.setRoundOrder(2);
        round2.setRoundName("Technical");
        round2.setRoundType(RoundType.TECHNICAL_INTERVIEW);
    }

    private Application makeApp(Long id, String status) {
        Student student = new Student();
        student.setStudentId(id + 1000);
        student.setFullName("Student " + id);
        student.setCollegeRollNo("R" + id);

        Application app = new Application();
        app.setApplicationId(id);
        app.setStudent(student);
        app.setCompany(company);
        app.setPlacementDrive(drive);
        app.setStatus(status);
        return app;
    }

    private ApplicationRoundProgress makeProgress(Application app, DriveRound round, String status) {
        ApplicationRoundProgress p = new ApplicationRoundProgress();
        p.setProgressId(app.getApplicationId() * 100 + round.getRoundId());
        p.setApplication(app);
        p.setRound(round);
        p.setStatus(status);
        return p;
    }

    @Test
    void bulkShortlist_advancesCandidatesToNextRound() {
        Application app1 = makeApp(1L, ApplicationStatus.IN_PROGRESS.getValue());
        Application app2 = makeApp(2L, ApplicationStatus.IN_PROGRESS.getValue());
        ApplicationRoundProgress p1 = makeProgress(app1, round1, RoundProgressStatus.IN_REVIEW.getValue());
        ApplicationRoundProgress p2 = makeProgress(app2, round1, RoundProgressStatus.IN_REVIEW.getValue());

        when(driveRoundRepository.findById(100L)).thenReturn(Optional.of(round1));
        when(driveRoundRepository.findByDriveDriveIdAndRoundOrder(10L, 2)).thenReturn(Optional.of(round2));
        when(applicationRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(app1, app2));
        when(progressRepository.findByApplicationIdsAndRoundId(any(), eq(100L))).thenReturn(List.of(p1, p2));
        when(progressRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), List.of(2L), "Round 1 done");
        BulkShortlistResponse response = service.bulkShortlistAndAdvance(10L, 100L, request);

        assertThat(response.advancedCount()).isEqualTo(1);
        assertThat(response.rejectedCount()).isEqualTo(1);
        assertThat(response.nextRoundId()).isEqualTo(101L);
        assertThat(response.advancedApplicationIds()).containsExactly(1L);
        assertThat(response.rejectedApplicationIds()).containsExactly(2L);

        // Verify app1 advanced to IN_PROGRESS
        assertThat(app1.getStatus()).isEqualTo(ApplicationStatus.IN_PROGRESS.getValue());
        assertThat(app1.getCurrentRound().getRoundId()).isEqualTo(101L);

        // Verify app2 rejected
        assertThat(app2.getStatus()).isEqualTo(ApplicationStatus.REJECTED.getValue());
    }

    @Test
    void bulkShortlist_finalRound_marksSelectedNotNextRound() {
        Application app1 = makeApp(1L, ApplicationStatus.IN_PROGRESS.getValue());
        ApplicationRoundProgress p1 = makeProgress(app1, round2, RoundProgressStatus.IN_REVIEW.getValue());

        when(driveRoundRepository.findById(101L)).thenReturn(Optional.of(round2));
        when(driveRoundRepository.findByDriveDriveIdAndRoundOrder(10L, 3)).thenReturn(Optional.empty());
        when(applicationRepository.findAllById(List.of(1L))).thenReturn(List.of(app1));
        when(progressRepository.findByApplicationIdsAndRoundId(any(), eq(101L))).thenReturn(List.of(p1));
        when(progressRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), List.of(), "Final round");
        BulkShortlistResponse response = service.bulkShortlistAndAdvance(10L, 101L, request);

        assertThat(response.nextRoundId()).isNull();
        assertThat(response.advancedCount()).isEqualTo(1);
        assertThat(app1.getStatus()).isEqualTo(ApplicationStatus.PLACED.getValue());
    }

    @Test
    void bulkShortlist_roundNotInDrive_throws() {
        DriveRound otherRound = new DriveRound();
        otherRound.setRoundId(999L);
        PlacementDrive otherDrive = new PlacementDrive();
        otherDrive.setDriveId(99L);
        otherRound.setDrive(otherDrive);
        otherRound.setRoundOrder(1);

        when(driveRoundRepository.findById(999L)).thenReturn(Optional.of(otherRound));

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), null, null);
        assertThatThrownBy(() -> service.bulkShortlistAndAdvance(10L, 999L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not belong to the specified drive");
    }

    @Test
    void bulkShortlist_terminalApplication_throwsConflict() {
        Application app = makeApp(1L, ApplicationStatus.REJECTED.getValue());
        ApplicationRoundProgress p = makeProgress(app, round1, RoundProgressStatus.IN_REVIEW.getValue());

        when(driveRoundRepository.findById(100L)).thenReturn(Optional.of(round1));
        when(driveRoundRepository.findByDriveDriveIdAndRoundOrder(10L, 2)).thenReturn(Optional.of(round2));
        when(applicationRepository.findAllById(any())).thenReturn(List.of(app));

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), List.of(), null);
        assertThatThrownBy(() -> service.bulkShortlistAndAdvance(10L, 100L, request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("terminal state");
    }

    @Test
    void bulkShortlist_applicationNotInDrive_throwsBadRequest() {
        PlacementDrive otherDrive = new PlacementDrive();
        otherDrive.setDriveId(99L);

        Application app = makeApp(1L, ApplicationStatus.IN_PROGRESS.getValue());
        app.setPlacementDrive(otherDrive);

        when(driveRoundRepository.findById(100L)).thenReturn(Optional.of(round1));
        when(driveRoundRepository.findByDriveDriveIdAndRoundOrder(10L, 2)).thenReturn(Optional.of(round2));
        when(applicationRepository.findAllById(any())).thenReturn(List.of(app));

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), List.of(), null);
        assertThatThrownBy(() -> service.bulkShortlistAndAdvance(10L, 100L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not belong to drive");
    }

    @Test
    void bulkShortlist_missingProgressRow_throwsBadRequest() {
        Application app1 = makeApp(1L, ApplicationStatus.IN_PROGRESS.getValue());

        when(driveRoundRepository.findById(100L)).thenReturn(Optional.of(round1));
        when(driveRoundRepository.findByDriveDriveIdAndRoundOrder(10L, 2)).thenReturn(Optional.of(round2));
        when(applicationRepository.findAllById(any())).thenReturn(List.of(app1));
        when(progressRepository.findByApplicationIdsAndRoundId(any(), eq(100L))).thenReturn(List.of());

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), List.of(), null);
        assertThatThrownBy(() -> service.bulkShortlistAndAdvance(10L, 100L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("No progress entry found");
    }

    @Test
    void bulkShortlist_overlapBetweenShortlistedAndRejected_throwsBadRequest() {
        when(driveRoundRepository.findById(100L)).thenReturn(Optional.of(round1));
        when(driveRoundRepository.findByDriveDriveIdAndRoundOrder(10L, 2)).thenReturn(Optional.of(round2));

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), List.of(1L), null);
        assertThatThrownBy(() -> service.bulkShortlistAndAdvance(10L, 100L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("cannot be in both");
    }

    @Test
    void bulkShortlist_derivesRejectedIdsWhenNotProvided() {
        Application app1 = makeApp(1L, ApplicationStatus.IN_PROGRESS.getValue());
        Application app2 = makeApp(2L, ApplicationStatus.IN_PROGRESS.getValue());
        Application app3 = makeApp(3L, ApplicationStatus.IN_PROGRESS.getValue());
        ApplicationRoundProgress p1 = makeProgress(app1, round1, RoundProgressStatus.IN_REVIEW.getValue());
        ApplicationRoundProgress p2 = makeProgress(app2, round1, RoundProgressStatus.IN_REVIEW.getValue());
        ApplicationRoundProgress p3 = makeProgress(app3, round1, RoundProgressStatus.IN_REVIEW.getValue());

        when(driveRoundRepository.findById(100L)).thenReturn(Optional.of(round1));
        when(driveRoundRepository.findByDriveDriveIdAndRoundOrder(10L, 2)).thenReturn(Optional.of(round2));
        when(progressRepository.findByRoundRoundId(100L)).thenReturn(List.of(p1, p2, p3));
        when(applicationRepository.findAllById(any())).thenReturn(List.of(app1, app2, app3));
        when(progressRepository.findByApplicationIdsAndRoundId(any(), eq(100L))).thenReturn(List.of(p1, p2, p3));
        when(progressRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Only shortlist app1, don't specify rejected — app2 and app3 should be auto-rejected
        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), null, null);
        BulkShortlistResponse response = service.bulkShortlistAndAdvance(10L, 100L, request);

        assertThat(response.advancedCount()).isEqualTo(1);
        assertThat(response.rejectedCount()).isEqualTo(2);
        assertThat(response.rejectedApplicationIds()).containsExactlyInAnyOrder(2L, 3L);
    }

    @Test
    void initializeFirstRoundProgress_createsProgressRow() {
        Application app = makeApp(1L, ApplicationStatus.APPROVED_BY_MENTOR.getValue());

        when(driveRoundRepository.findFirstByDriveDriveIdOrderByRoundOrderAsc(10L)).thenReturn(Optional.of(round1));
        when(progressRepository.findByApplicationApplicationIdAndRoundRoundId(1L, 100L)).thenReturn(Optional.empty());
        when(progressRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.initializeFirstRoundProgress(app);

        ArgumentCaptor<ApplicationRoundProgress> captor = ArgumentCaptor.forClass(ApplicationRoundProgress.class);
        verify(progressRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(RoundProgressStatus.PENDING.getValue());
        assertThat(captor.getValue().getRound().getRoundId()).isEqualTo(100L);
        assertThat(app.getCurrentRound().getRoundId()).isEqualTo(100L);
    }

    @Test
    void initializeFirstRoundProgress_noRounds_skips() {
        Application app = makeApp(1L, ApplicationStatus.APPROVED_BY_MENTOR.getValue());

        when(driveRoundRepository.findFirstByDriveDriveIdOrderByRoundOrderAsc(10L)).thenReturn(Optional.empty());

        service.initializeFirstRoundProgress(app);

        verify(progressRepository, never()).save(any());
    }

    @Test
    void initializeFirstRoundProgress_alreadyInitialized_skips() {
        Application app = makeApp(1L, ApplicationStatus.APPROVED_BY_MENTOR.getValue());
        ApplicationRoundProgress existing = makeProgress(app, round1, RoundProgressStatus.PENDING.getValue());

        when(driveRoundRepository.findFirstByDriveDriveIdOrderByRoundOrderAsc(10L)).thenReturn(Optional.of(round1));
        when(progressRepository.findByApplicationApplicationIdAndRoundRoundId(1L, 100L)).thenReturn(Optional.of(existing));

        service.initializeFirstRoundProgress(app);

        verify(progressRepository, never()).save(any());
    }

    @Test
    void roundNotFound_throwsResourceNotFoundException() {
        when(driveRoundRepository.findById(999L)).thenReturn(Optional.empty());

        BulkShortlistRequest request = new BulkShortlistRequest(List.of(1L), null, null);
        assertThatThrownBy(() -> service.bulkShortlistAndAdvance(10L, 999L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
