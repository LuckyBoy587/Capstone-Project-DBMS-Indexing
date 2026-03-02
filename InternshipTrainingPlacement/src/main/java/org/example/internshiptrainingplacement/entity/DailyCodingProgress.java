package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "DAILY_CODING_PROGRESS")
@Getter
@Setter
public class DailyCodingProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "progress_id")
    private Long progressId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private LeetCodeAccount account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "progress_date", nullable = false)
    private LocalDate progressDate;

    @Column(name = "problems_solved_today", nullable = false)
    private Integer problemsSolvedToday;

    @Column(name = "easy_solved_total", nullable = false)
    private Integer easySolvedTotal;

    @Column(name = "medium_solved_total", nullable = false)
    private Integer mediumSolvedTotal;

    @Column(name = "hard_solved_total", nullable = false)
    private Integer hardSolvedTotal;

    @Column(name = "total_accepted_submissions")
    private Integer totalAcceptedSubmissions;

    @Column(name = "total_submissions")
    private Integer totalSubmissions;

    @Column(name = "current_streak", nullable = false)
    private Integer currentStreak;

    @Column(name = "longest_streak")
    private Integer longestStreak;

    @Column(name = "active_days_365")
    private Integer activeDays365;

    @Column(name = "active_days_30")
    private Integer activeDays30;

    @Column(name = "total_active_days")
    private Integer totalActiveDays;

    @Column(name = "total_days_span")
    private Integer totalDaysSpan;

    @Column(name = "average_gap")
    private Double averageGap;

    @Column(name = "total_problems_solved")
    private Integer totalProblemsSolved;

    @Column(name = "easy_beats_percentage")
    private Double easyBeatsPercentage;

    @Column(name = "medium_beats_percentage")
    private Double mediumBeatsPercentage;

    @Column(name = "hard_beats_percentage")
    private Double hardBeatsPercentage;

    @Column(name = "contest_rating")
    private Integer contestRating;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
