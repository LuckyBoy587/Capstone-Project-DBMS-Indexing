package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.util.List;

public record AcademicOverviewResponse(
        Long studentId,
        String studentName,
        BigDecimal overallAcademicScore,
        List<AcademicSemesterSummaryResponse> semesters
) {
}
