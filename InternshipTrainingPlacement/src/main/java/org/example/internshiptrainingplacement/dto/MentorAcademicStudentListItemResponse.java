package org.example.internshiptrainingplacement.dto;

public record MentorAcademicStudentListItemResponse(
        Long studentId,
        String studentName,
        String registerNumber,
        String department,
        Integer graduationYear
) {
}
