package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SupervisorFeedback {

    private Long feedbackId;
    private Long applicationId;
    @Exclude
    private Application application; // reference helper

    private Integer technicalRating;
    private Integer softSkillsRating;
    private String comments;
    private Boolean isVerified = false;

    public SupervisorFeedback() {}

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
}
