package org.example.internshiptrainingplacement.dto;

public record MentorProfileResponse(
    Long mentorId,
    String fullName,
    String email,
    String department,
    String section,
    Integer graduationYear
) {
}
