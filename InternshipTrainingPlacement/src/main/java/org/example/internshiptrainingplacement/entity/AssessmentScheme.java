package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ASSESSMENT_SCHEME")
@Getter
@Setter
public class AssessmentScheme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "scheme_id")
    private Long schemeId;

    @Column(name = "scheme_name", nullable = false, length = 80)
    private String schemeName;

    @Column(name = "subject_type", nullable = false, length = 30)
    private String subjectType;

    @Column(name = "cia1_max", nullable = false, precision = 5, scale = 2)
    private BigDecimal cia1Max;

    @Column(name = "cia2_max", nullable = false, precision = 5, scale = 2)
    private BigDecimal cia2Max;

    @Column(name = "practical_max", nullable = false, precision = 5, scale = 2)
    private BigDecimal practicalMax;

    @Column(name = "final_max", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalMax;

    @Column(name = "cia1_weight", nullable = false, precision = 6, scale = 2)
    private BigDecimal cia1Weight;

    @Column(name = "cia2_weight", nullable = false, precision = 6, scale = 2)
    private BigDecimal cia2Weight;

    @Column(name = "practical_weight", nullable = false, precision = 6, scale = 2)
    private BigDecimal practicalWeight;

    @Column(name = "final_weight", nullable = false, precision = 6, scale = 2)
    private BigDecimal finalWeight;

    @Column(name = "pass_rules", length = 500)
    private String passRules;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
