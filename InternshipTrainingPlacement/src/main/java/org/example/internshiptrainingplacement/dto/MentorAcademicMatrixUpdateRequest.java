package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record MentorAcademicMatrixUpdateRequest(
        @NotNull(message = "Semester number is required")
        @Min(value = 1, message = "Semester must be at least 1")
        @Max(value = 12, message = "Semester must be at most 12")
        Integer semesterNo,
        @NotNull(message = "Academic year is required")
        @Min(value = 2000, message = "Academic year is invalid")
        @Max(value = 2100, message = "Academic year is invalid")
        Integer academicYear,
        @NotBlank(message = "Subject code is required")
        String subjectCode,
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
