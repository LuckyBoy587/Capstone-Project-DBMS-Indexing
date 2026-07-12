package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "application_round_progresses")
public class ApplicationRoundProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long progressId;
    
    @Column(name = "application_id", insertable = false, updatable = false)
    private Long applicationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Column(name = "round_id", insertable = false, updatable = false)
    private Long roundId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "round_id", nullable = false)
    private DriveRound round;

    private String status = "in_review";
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ApplicationRoundProgress() {}

    public Application getApplication() {
        if (application == null && applicationId != null) {
            application = new Application();
            application.setApplicationId(applicationId);
        }
        return application;
    }

    public void setApplication(Application application) {
        this.application = application;
        if (application != null) {
            this.applicationId = application.getApplicationId();
        }
    }

    public DriveRound getRound() {
        if (round == null && roundId != null) {
            round = new DriveRound();
            round.setRoundId(roundId);
        }
        return round;
    }

    public void setRound(DriveRound round) {
        this.round = round;
        if (round != null) {
            this.roundId = round.getRoundId();
        }
    }
}