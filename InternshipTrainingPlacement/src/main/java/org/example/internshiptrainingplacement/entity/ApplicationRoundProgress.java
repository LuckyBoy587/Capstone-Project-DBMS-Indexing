package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class ApplicationRoundProgress {

    private Long progressId;
    
    private Long applicationId;
    @Exclude
    private Application application; // reference helper

    private Long roundId;
    @Exclude
    private DriveRound round; // reference helper

    private String status = "in_review";
    private String notes;
    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    public ApplicationRoundProgress() {}

    @Exclude
    public Application getApplication() {
        if (application == null && applicationId != null) {
            application = new Application();
            application.setApplicationId(applicationId);
        }
        return application;
    }

    @Exclude
    public void setApplication(Application application) {
        this.application = application;
        if (application != null) {
            this.applicationId = application.getApplicationId();
        }
    }

    @Exclude
    public DriveRound getRound() {
        if (round == null && roundId != null) {
            round = new DriveRound();
            round.setRoundId(roundId);
        }
        return round;
    }

    @Exclude
    public void setRound(DriveRound round) {
        this.round = round;
        if (round != null) {
            this.roundId = round.getRoundId();
        }
    }

    @Exclude
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Exclude
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Exclude
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PropertyName("createdAt")
    public java.util.Date getCreatedAtDate() {
        return createdAt == null ? null : java.sql.Timestamp.valueOf(createdAt);
    }

    @PropertyName("createdAt")
    public void setCreatedAtDate(java.util.Date date) {
        this.createdAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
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