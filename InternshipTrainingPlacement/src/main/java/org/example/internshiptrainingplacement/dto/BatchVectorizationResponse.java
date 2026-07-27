package org.example.internshiptrainingplacement.dto;

public record BatchVectorizationResponse(
        int totalFound,
        int successCount,
        int failedCount,
        String message
) {}
