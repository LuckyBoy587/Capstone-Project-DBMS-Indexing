package org.example.internshiptrainingplacement.dto;

import java.time.LocalDateTime;

public record MentorAssignmentResponse(
        Long studentId,
        Long mentorId,
        String mentorName,
        String mentorDepartment,
        LocalDateTime assignedAt,
        Boolean isActive
) {
}
