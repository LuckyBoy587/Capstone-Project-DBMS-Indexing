package org.example.internshiptrainingplacement.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record BulkShortlistRequest(
        @NotEmpty(message = "At least one shortlisted application ID is required")
        List<Long> shortlistedApplicationIds,
        List<Long> rejectedApplicationIds,
        String notes
) {
}
