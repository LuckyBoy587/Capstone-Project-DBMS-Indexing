package org.example.internshiptrainingplacement.dto;

import java.time.LocalDateTime;

public record ResumeDownloadResponse(
        String fileName,
        String fileType,
        byte[] fileData,
        Long fileSize,
        LocalDateTime uploadedAt,
        String resumeDriveUrl
) {
}