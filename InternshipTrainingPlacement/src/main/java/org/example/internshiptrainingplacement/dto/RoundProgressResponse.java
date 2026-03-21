package org.example.internshiptrainingplacement.dto;

import java.time.LocalDateTime;
import org.example.internshiptrainingplacement.entity.RoundType;

public record RoundProgressResponse(
        Long progressId,
        Long applicationId,
        Long roundId,
        String roundName,
        RoundType roundType,
        Integer roundOrder,
        LocalDateTime scheduledAt,
        String status,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}