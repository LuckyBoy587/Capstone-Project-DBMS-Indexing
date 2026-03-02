package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RecruiterStudentResponse(
        Long studentId,
        String fullName,
        String collegeEmail,
        String personalEmail,
        String department,
        Integer yearOfStudy,
        Integer graduationYear,
        BigDecimal cgpa,
        String onboardingStatus,
        String githubUsername,
        String githubUrl,
        BigDecimal latestTotalScore,
        LocalDateTime lastComputedAt
) {
}