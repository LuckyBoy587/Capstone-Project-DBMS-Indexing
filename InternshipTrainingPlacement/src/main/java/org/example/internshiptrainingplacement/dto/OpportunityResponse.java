package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OpportunityResponse(
        Long opportunityId,
        Long companyId,
        String companyName,
        String industry,
        String websiteUrl,
        String title,
        String description,
        String stipendRange,
        String location,
        Boolean isPpoEligible,
        BigDecimal minCgpa,
        BigDecimal minReadinessScore,
        String requiredSkills,
        String status,
        LocalDateTime deadline,
        LocalDateTime createdAt
) {
}
