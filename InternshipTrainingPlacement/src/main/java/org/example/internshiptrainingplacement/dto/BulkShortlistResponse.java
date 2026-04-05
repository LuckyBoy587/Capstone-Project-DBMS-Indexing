package org.example.internshiptrainingplacement.dto;

import java.util.List;

public record BulkShortlistResponse(
        Long driveId,
        Long completedRoundId,
        Long nextRoundId,
        int advancedCount,
        int rejectedCount,
        List<Long> advancedApplicationIds,
        List<Long> rejectedApplicationIds
) {
}
