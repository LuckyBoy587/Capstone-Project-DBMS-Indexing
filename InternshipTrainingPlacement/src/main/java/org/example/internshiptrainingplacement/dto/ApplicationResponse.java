package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApplicationResponse(
        Long applicationId,
        Long studentId,
        String studentName,
        Long companyId,
        String companyName,
        Long driveId,
        String driveTitle,
        String status,
        BigDecimal readinessScoreAtApplication,
        LocalDateTime appliedAt,
        LocalDateTime updatedAt,
        String notes
) {
}
