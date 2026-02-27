package org.example.internshiptrainingplacement.dto;

import java.time.LocalDateTime;

public record StudentSkillResponse(
        Long skillId,
        String skillName,
        String category,
        Integer proficiencyLevel,
        Boolean isVerified,
        String source,
        LocalDateTime updatedAt
) {
}
