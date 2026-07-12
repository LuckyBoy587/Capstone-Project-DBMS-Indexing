package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "application_mentor_approvals")
public class ApplicationMentorApproval implements Persistable<Long> {

    @Id
    private Long applicationId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "application_id")
    private Application application;

    private Long approvalId;

    @Column(name = "mentor_id", insertable = false, updatable = false)
    private Long mentorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentor_id")
    private FacultyMentor mentor;

    private String decisionStatus = "pending";
    private String remarks;
    private LocalDateTime decidedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNewEntry = true;

    public ApplicationMentorApproval() {}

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

    public FacultyMentor getMentor() {
        if (mentor == null && mentorId != null) {
            mentor = new FacultyMentor();
            mentor.setMentorId(mentorId);
        }
        return mentor;
    }

    public void setMentor(FacultyMentor mentor) {
        this.mentor = mentor;
        if (mentor != null) {
            this.mentorId = mentor.getMentorId();
        }
    }
}
