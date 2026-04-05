package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;

public record AcademicSemesterAggregateItemResponse(
        Integer semesterNo,
        Integer academicYear,
        BigDecimal academicScore,
        Integer totalCredits,
        String status
) {
}
