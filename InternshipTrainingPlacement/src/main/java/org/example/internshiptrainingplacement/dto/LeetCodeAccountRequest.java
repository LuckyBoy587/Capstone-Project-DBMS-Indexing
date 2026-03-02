package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LeetCodeAccountRequest(
    @NotBlank(message = "LeetCode username is required")
    @Size(max = 100, message = "Username must not exceed 100 characters")
    String username
) {
}
