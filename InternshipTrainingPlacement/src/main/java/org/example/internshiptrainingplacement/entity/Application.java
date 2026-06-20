package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class Application {

    private Long applicationId;

    private Long studentId;
    @Exclude
    private Student student; // reference helper

    private Long companyId;
    @Exclude
    private Company company; // reference helper

    private Long driveId;
    @Exclude
    private PlacementDrive placementDrive; // reference helper

    private String status;
    private Double readinessScoreAtApply;

    @Exclude
    private LocalDateTime appliedAt;
    @Exclude
    private LocalDateTime updatedAt;
    private String notes;

    private Long currentRoundId;
    @Exclude
    private DriveRound currentRound; // reference helper

    // Embedded 1:1 structures
    private ApplicationMentorApproval mentorApproval;
    private SupervisorFeedback supervisorFeedback;

    public Application() {}

    @Exclude
    public Student getStudent() {
        if (student == null && studentId != null) {
            student = new Student();
            student.setStudentId(studentId);
        }
        return student;
    }

    @Exclude
    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getStudentId();
        }
    }

    @Exclude
    public Company getCompany() {
        if (company == null && companyId != null) {
            company = new Company();
            company.setCompanyId(companyId);
        }
        return company;
    }

    @Exclude
    public void setCompany(Company company) {
        this.company = company;
        if (company != null) {
            this.companyId = company.getCompanyId();
        }
    }

    @Exclude
    public PlacementDrive getPlacementDrive() {
        if (placementDrive == null && driveId != null) {
            placementDrive = new PlacementDrive();
            placementDrive.setDriveId(driveId);
        }
        return placementDrive;
    }

    @Exclude
    public void setPlacementDrive(PlacementDrive placementDrive) {
        this.placementDrive = placementDrive;
        if (placementDrive != null) {
            this.driveId = placementDrive.getDriveId();
        }
    }

    @Exclude
    public DriveRound getCurrentRound() {
        if (currentRound == null && currentRoundId != null) {
            currentRound = new DriveRound();
            currentRound.setRoundId(currentRoundId);
        }
        return currentRound;
    }

    @Exclude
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

    @Exclude
    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    @Exclude
    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    @Exclude
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Exclude
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PropertyName("appliedAt")
    public java.util.Date getAppliedAtDate() {
        return appliedAt == null ? null : java.sql.Timestamp.valueOf(appliedAt);
    }

    @PropertyName("appliedAt")
    public void setAppliedAtDate(java.util.Date date) {
        this.appliedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }

    @PropertyName("updatedAt")
    public java.util.Date getUpdatedAtDate() {
        return updatedAt == null ? null : java.sql.Timestamp.valueOf(updatedAt);
    }

    @PropertyName("updatedAt")
    public void setUpdatedAtDate(java.util.Date date) {
        this.updatedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
