package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StudentSectionUpdateRequest(
    @NotBlank(message = "Section is required")
    @Pattern(regexp = "^[A-Za-z]$", message = "Section must be a single alphabet character")
    String section
) {
}
