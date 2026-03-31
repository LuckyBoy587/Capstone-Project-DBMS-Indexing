package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotNull;

public record MentorAssignmentRequest(
        @NotNull(message = "Mentor ID is required")
        Long mentorId
) {
}
