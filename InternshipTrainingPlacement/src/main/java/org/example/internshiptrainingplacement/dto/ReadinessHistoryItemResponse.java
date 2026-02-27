package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReadinessHistoryItemResponse(
        LocalDate date,
        BigDecimal totalScore,
        BigDecimal dsaScore,
        BigDecimal consistencyScore,
        BigDecimal academicScore,
        BigDecimal skillScore,
        String formulaVersion
) {
}
