package org.example.internshiptrainingplacement.dto;

import java.time.LocalDate;

public record StudentProgressResponse(
        LocalDate progressDate,
        Integer problemsSolvedToday,
        Integer easySolvedTotal,
        Integer mediumSolvedTotal,
        Integer hardSolvedTotal,
        Integer currentStreak,
        Integer totalActiveDays,
        Integer totalDaysSpan,
        Double averageGap,
        Integer totalProblemsSolved,
        Integer contestRating
) {
}
