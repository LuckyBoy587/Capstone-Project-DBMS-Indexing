package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class LeetCodeAccount {

    private Long accountId;
    private Long studentId;
    @Exclude
    private Student student; // reference helper
    private String leetcodeUsername;
    private Boolean isVerified = false;
    private Integer totalSolvedCache = 0;
    @Exclude
    private LocalDateTime lastSyncedAt;
    @Exclude
    private LocalDateTime createdAt;

    public LeetCodeAccount() {}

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
    public LocalDateTime getLastSyncedAt() {
        return lastSyncedAt;
    }

    @Exclude
    public void setLastSyncedAt(LocalDateTime lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }

    @Exclude
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PropertyName("lastSyncedAt")
    public java.util.Date getLastSyncedAtDate() {
        return lastSyncedAt == null ? null : java.sql.Timestamp.valueOf(lastSyncedAt);
    }

    @PropertyName("lastSyncedAt")
    public void setLastSyncedAtDate(java.util.Date date) {
        this.lastSyncedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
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
