package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StudentSkillCreateRequest(
        @NotBlank(message = "skillName is required")
        String skillName,
        @NotBlank(message = "category is required")
        String category,
        @Min(value = 1, message = "proficiencyLevel must be between 1 and 3")
        @Max(value = 3, message = "proficiencyLevel must be between 1 and 3")
        Integer proficiencyLevel
) {
}
