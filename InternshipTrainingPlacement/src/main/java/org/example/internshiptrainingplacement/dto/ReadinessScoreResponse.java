package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReadinessScoreResponse(
        Long scoreId,
        BigDecimal totalScore,
        BigDecimal dsaScore,
        BigDecimal consistencyScore,
        BigDecimal academicScore,
        BigDecimal skillScore,
        String scoreFormulaVersion,
        LocalDateTime computedAt
) {
}