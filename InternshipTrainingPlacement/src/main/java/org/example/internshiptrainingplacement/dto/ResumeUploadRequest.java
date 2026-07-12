package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;

public record ResumeUploadRequest(
        @NotBlank(message = "Resume drive URL is required")
        String resumeDriveUrl
) {
}
