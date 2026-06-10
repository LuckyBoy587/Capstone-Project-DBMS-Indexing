package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record MentorProfileUpdateRequest(
    @NotBlank(message = "Department is required")
    String department,

    @NotBlank(message = "Section is required")
    @Pattern(regexp = "^[A-Za-z]$", message = "Section must be a single alphabet character")
    String section,

    @NotNull(message = "Graduation year is required")
    Integer graduationYear
) {
}
