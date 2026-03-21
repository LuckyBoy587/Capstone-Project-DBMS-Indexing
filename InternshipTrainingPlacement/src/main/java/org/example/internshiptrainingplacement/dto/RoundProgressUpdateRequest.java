package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;

public record RoundProgressUpdateRequest(
        @NotBlank(message = "Status is required")
        String status,
        String notes
) {
}