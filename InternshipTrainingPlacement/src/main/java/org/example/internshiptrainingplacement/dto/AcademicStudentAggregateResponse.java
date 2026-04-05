package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.util.List;

public record AcademicStudentAggregateResponse(
        Long studentId,
        String studentName,
        String department,
        Integer graduationYear,
        BigDecimal latestAcademicScore,
        BigDecimal overallAcademicScore,
        List<AcademicSemesterAggregateItemResponse> semesters
) {
}
