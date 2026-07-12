package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long applicationId;

    @Column(name = "student_id", insertable = false, updatable = false)
    private Long studentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "company_id", insertable = false, updatable = false)
    private Long companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "drive_id", insertable = false, updatable = false)
    private Long driveId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drive_id", nullable = false)
    private PlacementDrive placementDrive;

    private String status;
    private Double readinessScoreAtApply;

    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
    private String notes;

    @Column(name = "current_round_id", insertable = false, updatable = false)
    private Long currentRoundId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_round_id", nullable = true)
    private DriveRound currentRound;

    @OneToOne(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private ApplicationMentorApproval mentorApproval;

    @OneToOne(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private SupervisorFeedback supervisorFeedback;

    public Application() {}

    public Student getStudent() {
        if (student == null && studentId != null) {
            student = new Student();
            student.setStudentId(studentId);
        }
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getStudentId();
        }
    }

    public Company getCompany() {
        if (company == null && companyId != null) {
            company = new Company();
            company.setCompanyId(companyId);
        }
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
        if (company != null) {
            this.companyId = company.getCompanyId();
        }
    }

    public PlacementDrive getPlacementDrive() {
        if (placementDrive == null && driveId != null) {
            placementDrive = new PlacementDrive();
            placementDrive.setDriveId(driveId);
        }
        return placementDrive;
    }

    public void setPlacementDrive(PlacementDrive placementDrive) {
        this.placementDrive = placementDrive;
        if (placementDrive != null) {
            this.driveId = placementDrive.getDriveId();
        }
    }

    public DriveRound getCurrentRound() {
        if (currentRound == null && currentRoundId != null) {
            currentRound = new DriveRound();
            currentRound.setRoundId(currentRoundId);
        }
        return currentRound;
    }

    public void setCurrentRound(DriveRound currentRound) {
        this.currentRound = currentRound;
        if (currentRound != null) {
            this.currentRoundId = currentRound.getRoundId();
        }
    }

    public BigDecimal getReadinessScoreAtApply() {
        return readinessScoreAtApply == null ? null : BigDecimal.valueOf(readinessScoreAtApply);
    }

    public void setReadinessScoreAtApply(BigDecimal val) {
        this.readinessScoreAtApply = val == null ? null : val.doubleValue();
    }
}
