package org.example.internshiptrainingplacement.dto;

public record JobRecommendationResponse(
        Long driveId,
        String title,
        String jobRole,
        String location,
        Double similarityScore,
        Double overallFitScore
) {}
