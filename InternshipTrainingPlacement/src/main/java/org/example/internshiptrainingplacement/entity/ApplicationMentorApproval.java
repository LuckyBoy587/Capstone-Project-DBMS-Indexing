package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class ApplicationMentorApproval {

    private Long approvalId;
    private Long applicationId;
    @Exclude
    private Application application; // reference helper

    private Long mentorId;
    @Exclude
    private FacultyMentor mentor; // reference helper

    private String decisionStatus = "pending";
    private String remarks;
    @Exclude
    private LocalDateTime decidedAt;
    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    public ApplicationMentorApproval() {}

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
    public FacultyMentor getMentor() {
        if (mentor == null && mentorId != null) {
            mentor = new FacultyMentor();
            mentor.setMentorId(mentorId);
        }
        return mentor;
    }

    @Exclude
    public void setMentor(FacultyMentor mentor) {
        this.mentor = mentor;
        if (mentor != null) {
            this.mentorId = mentor.getMentorId();
        }
    }

    @Exclude
    public LocalDateTime getDecidedAt() {
        return decidedAt;
    }

    @Exclude
    public void setDecidedAt(LocalDateTime decidedAt) {
        this.decidedAt = decidedAt;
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

    @PropertyName("decidedAt")
    public java.util.Date getDecidedAtDate() {
        return decidedAt == null ? null : java.sql.Timestamp.valueOf(decidedAt);
    }

    @PropertyName("decidedAt")
    public void setDecidedAtDate(java.util.Date date) {
        this.decidedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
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
