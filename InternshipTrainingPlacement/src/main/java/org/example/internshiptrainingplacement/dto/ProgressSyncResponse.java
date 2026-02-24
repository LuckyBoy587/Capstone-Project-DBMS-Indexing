package org.example.internshiptrainingplacement.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProgressSyncResponse(
        LocalDate progressDate,
        Integer problemsSolvedToday,
        Integer easySolvedTotal,
        Integer mediumSolvedTotal,
        Integer hardSolvedTotal,
        Integer currentStreak,
        Integer contestRating,
        LocalDateTime syncedAt
) {
}