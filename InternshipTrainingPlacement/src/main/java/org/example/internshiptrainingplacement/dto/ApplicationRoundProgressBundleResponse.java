package org.example.internshiptrainingplacement.dto;

import java.util.List;

public record ApplicationRoundProgressBundleResponse(
        ApplicationResponse application,
        List<RoundProgressResponse> rounds
) {
}