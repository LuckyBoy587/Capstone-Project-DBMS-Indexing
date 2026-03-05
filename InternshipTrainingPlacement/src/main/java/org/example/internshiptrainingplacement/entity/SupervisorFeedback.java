package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "SUPERVISOR_FEEDBACK")
@Getter
@Setter
public class SupervisorFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feedback_id")
    private Long feedbackId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private Application application;

    @Column(name = "technical_rating")
    private Integer technicalRating;

    @Column(name = "soft_skills_rating")
    private Integer softSkillsRating;

    @Column(name = "comments", columnDefinition = "TEXT")
    private String comments;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified = false;
}
