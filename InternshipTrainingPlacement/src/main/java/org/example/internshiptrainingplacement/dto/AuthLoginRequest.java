package org.example.internshiptrainingplacement.dto;

public record AuthLoginRequest(
        String email,
        String password
) {
}