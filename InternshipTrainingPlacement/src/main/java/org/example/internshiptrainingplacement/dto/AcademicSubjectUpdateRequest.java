package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AcademicSubjectUpdateRequest(
        @NotBlank(message = "Subject code is required")
        String subjectCode,
        @NotBlank(message = "Subject name is required")
        String subjectName,
        @NotBlank(message = "Subject type is required")
        String subjectType,
        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be at least 1")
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
        String remarks
) {
}
