package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OpportunityCreateRequest(
    @NotNull(message = "companyId is required")
    Long companyId,

    @NotBlank(message = "title is required")
    String title,

    String description,
    String stipendRange,
    String location,
    Boolean isPpoEligible,
    BigDecimal minCgpa,
    BigDecimal minReadinessScore,
    String requiredSkills,
    LocalDateTime deadline
) {
}
