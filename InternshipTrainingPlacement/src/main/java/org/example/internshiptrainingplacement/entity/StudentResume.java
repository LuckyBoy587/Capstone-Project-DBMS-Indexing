package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class StudentResume {

    private Long id;
    private Long studentId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String resumeDriveUrl;
    
    @Exclude
    private LocalDateTime uploadedAt;
    @Exclude
    private LocalDateTime updatedAt;

    public StudentResume() {}

    @Exclude
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    @Exclude
    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    @Exclude
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Exclude
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PropertyName("uploadedAt")
    public java.util.Date getUploadedAtDate() {
        return uploadedAt == null ? null : java.sql.Timestamp.valueOf(uploadedAt);
    }

    @PropertyName("uploadedAt")
    public void setUploadedAtDate(java.util.Date date) {
        this.uploadedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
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