package org.example.internshiptrainingplacement.dto;

import java.util.List;

public record AcademicSemesterDetailResponse(
        AcademicSemesterSummaryResponse semester,
        List<AcademicSubjectRecordResponse> subjects
) {
}
