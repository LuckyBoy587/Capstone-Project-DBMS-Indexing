package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class DriveRound {

    private Long roundId;
    private Long driveId;
    @Exclude
    private PlacementDrive drive; // reference helper

    private String roundName;
    private RoundType roundType;
    private Integer roundOrder = 0;

    @Exclude
    private LocalDateTime scheduledAt;
    private String venueOrLink;
    private String instructions;

    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    public DriveRound() {}

    @Exclude
    public PlacementDrive getDrive() {
        if (drive == null && driveId != null) {
            drive = new PlacementDrive();
            drive.setDriveId(driveId);
        }
        return drive;
    }

    @Exclude
    public void setDrive(PlacementDrive drive) {
        this.drive = drive;
        if (drive != null) {
            this.driveId = drive.getDriveId();
        }
    }

    @Exclude
    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    @Exclude
    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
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

    @PropertyName("scheduledAt")
    public java.util.Date getScheduledAtDate() {
        return scheduledAt == null ? null : java.sql.Timestamp.valueOf(scheduledAt);
    }

    @PropertyName("scheduledAt")
    public void setScheduledAtDate(java.util.Date date) {
        this.scheduledAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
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
