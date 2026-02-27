package org.example.internshiptrainingplacement.dto;

import java.time.LocalDate;

public record StudentProgressResponse(
        LocalDate progressDate,
        Integer problemsSolvedToday,
        Integer easySolvedTotal,
        Integer mediumSolvedTotal,
        Integer hardSolvedTotal,
        Integer currentStreak,
        Integer contestRating
) {
}
