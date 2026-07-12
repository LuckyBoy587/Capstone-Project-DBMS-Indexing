package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

@Getter
@Setter
@Entity
@Table(name = "supervisor_feedbacks")
public class SupervisorFeedback implements Persistable<Long> {

    @Id
    private Long applicationId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "application_id")
    private Application application;

    private Long feedbackId;
    private Integer technicalRating;
    private Integer softSkillsRating;
    private String comments;
    private Boolean isVerified = false;

    @Transient
    private boolean isNewEntry = true;

    public SupervisorFeedback() {}

    @Override
    public Long getId() {
        return applicationId;
    }

    @Override
    public boolean isNew() {
        return isNewEntry;
    }

    @PostLoad
    @PrePersist
    public void markNotNew() {
        this.isNewEntry = false;
    }

    public Application getApplication() {
        return application;
    }

    public void setApplication(Application application) {
        this.application = application;
        if (application != null) {
            this.applicationId = application.getApplicationId();
        }
    }
}
