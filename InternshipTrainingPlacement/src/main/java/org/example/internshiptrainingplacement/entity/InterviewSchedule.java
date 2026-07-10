package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class InterviewSchedule {

    private Long interviewId;
    private Long applicationId;
    @Exclude
    private Application application; // reference helper

    @Exclude
    private LocalDateTime scheduledAt;
    private Integer durationMins;
    private String mode;
    private String meetingLink;

    public InterviewSchedule() {}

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
    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    @Exclude
    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    @PropertyName("scheduledAt")
    public java.util.Date getScheduledAtDate() {
        return scheduledAt == null ? null : java.sql.Timestamp.valueOf(scheduledAt);
    }

    @PropertyName("scheduledAt")
    public void setScheduledAtDate(java.util.Date date) {
        this.scheduledAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
