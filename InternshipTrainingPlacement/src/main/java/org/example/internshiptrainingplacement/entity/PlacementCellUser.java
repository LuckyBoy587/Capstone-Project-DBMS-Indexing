package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class PlacementCellUser {

    private Long placementUserId;
    private String fullName;
    private String email;
    private String passwordHash;
    private Boolean isActive = true;
    @Exclude
    private LocalDateTime createdAt;

    public PlacementCellUser() {}

    @Exclude
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PropertyName("createdAt")
    public java.util.Date getCreatedAtDate() {
        return createdAt == null ? null : java.sql.Timestamp.valueOf(createdAt);
    }

    @PropertyName("createdAt")
    public void setCreatedAtDate(java.util.Date date) {
        this.createdAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
