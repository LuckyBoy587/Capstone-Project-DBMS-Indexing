package org.example.internshiptrainingplacement.dto.auth;

public record RoleLoginResponse(
        String token,
        String role,
        String email,
        String name
) {
}
