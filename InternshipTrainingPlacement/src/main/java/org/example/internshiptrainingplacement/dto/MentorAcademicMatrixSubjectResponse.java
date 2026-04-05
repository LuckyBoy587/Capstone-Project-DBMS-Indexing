package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;

public record MentorAcademicMatrixSubjectResponse(
        Long subjectRecordId,
        String subjectCode,
        String subjectName,
        String subjectType,
        Integer credits,
        BigDecimal cia1,
        BigDecimal cia2,
        BigDecimal practicalExam,
        BigDecimal finalExam,
        Boolean absentCia1,
        Boolean absentCia2,
        Boolean absentPractical,
        Boolean absentFinal,
        String remarks,
        BigDecimal subjectTotal
) {
}
