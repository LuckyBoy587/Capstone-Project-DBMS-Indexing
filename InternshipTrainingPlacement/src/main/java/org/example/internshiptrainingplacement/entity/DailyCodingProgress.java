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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "DAILY_CODING_PROGRESS")
public class DailyCodingProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "progress_id")
    private Long progressId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private CodingPlatformAccount account;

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

    @Column(name = "current_streak", nullable = false)
    private Integer currentStreak;

    @Column(name = "contest_rating")
    private Integer contestRating;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getProgressId() {
        return progressId;
    }

    public void setProgressId(Long progressId) {
        this.progressId = progressId;
    }

    public CodingPlatformAccount getAccount() {
        return account;
    }

    public void setAccount(CodingPlatformAccount account) {
        this.account = account;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public LocalDate getProgressDate() {
        return progressDate;
    }

    public void setProgressDate(LocalDate progressDate) {
        this.progressDate = progressDate;
    }

    public Integer getProblemsSolvedToday() {
        return problemsSolvedToday;
    }

    public void setProblemsSolvedToday(Integer problemsSolvedToday) {
        this.problemsSolvedToday = problemsSolvedToday;
    }

    public Integer getEasySolvedTotal() {
        return easySolvedTotal;
    }

    public void setEasySolvedTotal(Integer easySolvedTotal) {
        this.easySolvedTotal = easySolvedTotal;
    }

    public Integer getMediumSolvedTotal() {
        return mediumSolvedTotal;
    }

    public void setMediumSolvedTotal(Integer mediumSolvedTotal) {
        this.mediumSolvedTotal = mediumSolvedTotal;
    }

    public Integer getHardSolvedTotal() {
        return hardSolvedTotal;
    }

    public void setHardSolvedTotal(Integer hardSolvedTotal) {
        this.hardSolvedTotal = hardSolvedTotal;
    }

    public Integer getCurrentStreak() {
        return currentStreak;
    }

    public void setCurrentStreak(Integer currentStreak) {
        this.currentStreak = currentStreak;
    }

    public Integer getContestRating() {
        return contestRating;
    }

    public void setContestRating(Integer contestRating) {
        this.contestRating = contestRating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}