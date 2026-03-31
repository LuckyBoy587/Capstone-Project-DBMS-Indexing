package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;

public record MentorApprovalUpdateRequest(
        @NotBlank(message = "Decision is required")
        String decision,
        String remarks
) {
}
