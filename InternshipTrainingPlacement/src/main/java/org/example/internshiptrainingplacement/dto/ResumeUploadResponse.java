package org.example.internshiptrainingplacement.dto;

import java.time.LocalDateTime;

public record ResumeUploadResponse(
        String message,
        String fileName,
        String resumeDriveUrl,
        LocalDateTime uploadedAt
) {
}