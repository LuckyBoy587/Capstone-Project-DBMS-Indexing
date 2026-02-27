package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record ReadinessBreakdownResponse(
        BigDecimal dsaScore,
        BigDecimal consistencyScore,
        BigDecimal academicScore,
        BigDecimal skillScore,
        BigDecimal totalScore,
        String formulaVersion,
        LocalDateTime computedAt,
        Map<String, Object> dsaInputs,
        Map<String, Object> consistencyInputs,
        Map<String, Object> academicInputs,
        Map<String, Object> skillInputs
) {
}
