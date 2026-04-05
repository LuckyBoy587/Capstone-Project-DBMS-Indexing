package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;

public record AcademicCgpaResponse(
        BigDecimal cgpa,
        BigDecimal academicScore,
        Integer totalSubjectsConsidered,
        Integer totalSubjectsPassed,
        Integer totalSubjectsFailed,
        Integer totalSubjectsAbsent,
        Integer totalSubjectsIncomplete,
        Integer totalCreditsCounted,
        String gradingPolicy,
        String calculationNote
) {
}