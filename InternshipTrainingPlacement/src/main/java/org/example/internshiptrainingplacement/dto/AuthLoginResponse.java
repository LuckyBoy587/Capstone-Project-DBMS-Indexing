package org.example.internshiptrainingplacement.dto;

public record AuthLoginResponse(
        String token,
        StudentBasicDto student
) {
}