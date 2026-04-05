package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AcademicSemesterSummaryResponse(
        Long semesterRecordId,
        Integer semesterNo,
        Integer academicYear,
        String regulation,
        String schemeName,
        String status,
        BigDecimal totalMarks,
        Integer totalCredits,
        BigDecimal academicScore,
        String publishedBy,
        LocalDateTime publishedAt,
        LocalDateTime updatedAt
) {
}
