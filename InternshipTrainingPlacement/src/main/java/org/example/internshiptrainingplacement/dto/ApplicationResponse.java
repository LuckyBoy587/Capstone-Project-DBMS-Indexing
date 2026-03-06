package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long applicationId,
        Long companyId,
        String companyName,
        Long opportunityId,
        String opportunityTitle,
        String status,
        BigDecimal readinessScoreAtApplication,
        LocalDateTime appliedAt,
        LocalDateTime updatedAt,
        String notes
) {
}
