package org.example.internshiptrainingplacement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StudentProfileResponse(
        Long studentId,
        String fullName,
        String email,
        String phone,
        String collegeRollNo,
        String department,
        Integer yearOfStudy,
        Integer graduationYear,
        BigDecimal cgpa,
        String onboardingStatus,
        String codingUsername,
        String profileUrl,
        Boolean accountVerified,
        LocalDateTime lastSyncedAt
) {
}