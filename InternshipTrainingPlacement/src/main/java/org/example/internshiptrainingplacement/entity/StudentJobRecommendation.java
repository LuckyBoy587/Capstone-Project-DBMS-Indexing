package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "student_job_recommendations", uniqueConstraints = {
    @UniqueConstraint(name = "uq_student_drive", columnNames = {"student_id", "drive_id"})
})
public class StudentJobRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recommendationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drive_id", nullable = false)
    private PlacementDrive drive;

    private Double similarityScore;
    private Double skillMatchPercentage;
    private Double overallFitScore;

    private LocalDateTime calculatedAt;

    public StudentJobRecommendation() {}

    public StudentJobRecommendation(Student student, PlacementDrive drive, Double similarityScore, Double skillMatchPercentage, Double overallFitScore) {
        this.student = student;
        this.drive = drive;
        this.similarityScore = similarityScore;
        this.skillMatchPercentage = skillMatchPercentage;
        this.overallFitScore = overallFitScore;
        this.calculatedAt = LocalDateTime.now();
    }
}
