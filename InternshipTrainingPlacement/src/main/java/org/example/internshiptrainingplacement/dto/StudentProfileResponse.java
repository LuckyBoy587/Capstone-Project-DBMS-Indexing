package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StudentProfileResponse(
        Long studentId,
        String fullName,
        String email,
        String collegeEmail,
        String personalEmail,
        String phone,
        String collegeRollNo,
        String department,
        String section,
        Integer yearOfStudy,
        Integer graduationYear,
        BigDecimal cgpa,
        String onboardingStatus,
        String githubUsername,
        String githubUrl,
        String codingUsername,
        String profileUrl,
        Boolean accountVerified,
        LocalDateTime lastSyncedAt
) {
}