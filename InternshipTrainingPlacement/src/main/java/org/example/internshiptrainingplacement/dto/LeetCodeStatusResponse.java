package org.example.internshiptrainingplacement.dto;

import java.time.LocalDateTime;

public record LeetCodeStatusResponse(
        String username,
        Boolean isVerified,
        LocalDateTime lastSyncAt,
        String lastSyncStatus
) {
}
