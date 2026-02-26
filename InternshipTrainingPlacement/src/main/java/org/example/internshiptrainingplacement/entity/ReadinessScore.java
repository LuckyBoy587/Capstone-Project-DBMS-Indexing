package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "READINESS_SCORE")
@Getter
@Setter
public class ReadinessScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "score_id")
    private Long scoreId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "total_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal totalScore;

    @Column(name = "dsa_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal dsaScore;

    @Column(name = "consistency_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal consistencyScore;

    @Column(name = "academic_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal academicScore;

    @Column(name = "skill_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal skillScore;

    @Column(name = "score_formula_version", nullable = false, length = 10)
    private String scoreFormulaVersion;

    @Column(name = "computed_at", insertable = false, updatable = false)
    private LocalDateTime computedAt;
}
