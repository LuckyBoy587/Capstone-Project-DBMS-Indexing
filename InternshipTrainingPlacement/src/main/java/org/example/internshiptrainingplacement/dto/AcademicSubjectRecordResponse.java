package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;

public record AcademicSubjectRecordResponse(
        Long subjectRecordId,
        String subjectCode,
        String subjectName,
        String subjectType,
        Integer credits,
        String schemeName,
        BigDecimal cia1,
        BigDecimal cia2,
        BigDecimal practicalExam,
        BigDecimal finalExam,
        Boolean absentCia1,
        Boolean absentCia2,
        Boolean absentPractical,
        Boolean absentFinal,
        String remarks,
        BigDecimal subjectTotal,
        BigDecimal cia1Max,
        BigDecimal cia2Max,
        BigDecimal practicalMax,
        BigDecimal finalMax,
        BigDecimal cia1Weight,
        BigDecimal cia2Weight,
        BigDecimal practicalWeight,
        BigDecimal finalWeight
) {
}
