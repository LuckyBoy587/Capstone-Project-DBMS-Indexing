package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplicationStatusUpdateRequest(
        @NotBlank(message = "status is required")
        String status,
        @Size(max = 2000, message = "notes must be at most 2000 characters")
        String notes
) {
}
