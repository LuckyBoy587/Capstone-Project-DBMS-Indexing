package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotNull;

public record ApplicationCreateRequest(
        @NotNull(message = "companyId is required")
        Long companyId,

        @NotNull(message = "opportunityId is required")
        Long opportunityId
) {
}
