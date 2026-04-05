package org.example.internshiptrainingplacement.dto;

import java.util.List;

public record MentorAcademicMatrixRowResponse(
        Long studentId,
        String studentName,
        String registerNumber,
        String department,
        Integer graduationYear,
        Long semesterRecordId,
        String semesterStatus,
        List<MentorAcademicMatrixSubjectResponse> subjects
) {
}
