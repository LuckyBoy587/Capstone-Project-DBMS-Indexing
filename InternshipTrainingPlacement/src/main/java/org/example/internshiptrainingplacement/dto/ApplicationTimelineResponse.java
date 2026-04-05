package org.example.internshiptrainingplacement.dto;

import java.util.List;

public record ApplicationTimelineResponse(
        Long applicationId,
        Long driveId,
        String driveTitle,
        String overallApplicationStatus,
        Long currentRoundId,
        List<RoundProgressResponse> rounds
) {
}
