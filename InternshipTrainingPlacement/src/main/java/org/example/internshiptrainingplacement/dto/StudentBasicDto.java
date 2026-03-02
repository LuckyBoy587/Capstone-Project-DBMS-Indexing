package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;

public record StudentBasicDto(
        Long studentId,
        String fullName,
        String email,
        String department,
        Integer yearOfStudy,
        Integer graduationYear,
        BigDecimal cgpa,
        String onboardingStatus,
        String githubUsername,
        String githubUrl
) {
}