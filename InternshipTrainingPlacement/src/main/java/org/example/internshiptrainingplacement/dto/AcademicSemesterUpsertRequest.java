package org.example.internshiptrainingplacement.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AcademicSemesterUpsertRequest(
        @NotNull(message = "Academic year is required")
        @Min(value = 2000, message = "Academic year is invalid")
        @Max(value = 2100, message = "Academic year is invalid")
        Integer academicYear,
        String regulation,
        @NotBlank(message = "Scheme name is required")
        String schemeName,
        @NotEmpty(message = "At least one subject is required")
        List<@Valid AcademicSubjectUpsertRequest> subjects
) {
}
