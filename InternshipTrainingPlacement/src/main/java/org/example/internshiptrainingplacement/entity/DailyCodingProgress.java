package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class DailyCodingProgress {

    private Long progressId;
    
    // IDs for Firestore storage
    private Long accountId;
    private Long studentId;
    
    // Parent references for service layer compatibility
    @Exclude
    private LeetCodeAccount account;
    @Exclude
    private Student student;

    @Exclude
    private LocalDate progressDate;
    private Integer problemsSolvedToday = 0;
    private Integer easySolvedTotal = 0;
    private Integer mediumSolvedTotal = 0;
    private Integer hardSolvedTotal = 0;
    private Integer totalAcceptedSubmissions = 0;
    private Integer totalSubmissions = 0;
    private Integer currentStreak = 0;
    private Integer longestStreak = 0;
    private Integer activeDays365 = 0;
    private Integer activeDays30 = 0;
    private Integer totalActiveDays = 0;
    private Integer totalDaysSpan = 0;
    private Double averageGap = 0.0;
    private Integer totalProblemsSolved = 0;
    private Double easyBeatsPercentage = 0.0;
    private Double mediumBeatsPercentage = 0.0;
    private Double hardBeatsPercentage = 0.0;
    private Integer contestRating;
    @Exclude
    private LocalDateTime createdAt;

    public DailyCodingProgress() {}

    // Helpers to support getStudent() and getAccount() safely
    @Exclude
    public Student getStudent() {
        if (student == null && studentId != null) {
            student = new Student();
            student.setStudentId(studentId);
        }
        return student;
    }

    @Exclude
    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getStudentId();
        }
    }

    @Exclude
    public LeetCodeAccount getAccount() {
        if (account == null && accountId != null) {
            account = new LeetCodeAccount();
            account.setAccountId(accountId);
        }
        return account;
    }

    @Exclude
    public void setAccount(LeetCodeAccount account) {
        this.account = account;
        if (account != null) {
            this.accountId = account.getAccountId();
        }
    }

    @Exclude
    public LocalDate getProgressDate() {
        return progressDate;
    }

    @Exclude
    public void setProgressDate(LocalDate progressDate) {
        this.progressDate = progressDate;
    }

    @Exclude
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @PropertyName("progressDate")
    public String getProgressDateStr() {
        return progressDate == null ? null : progressDate.toString();
    }

    @PropertyName("progressDate")
    public void setProgressDateStr(String str) {
        this.progressDate = str == null ? null : LocalDate.parse(str);
    }

    @PropertyName("createdAt")
    public java.util.Date getCreatedAtDate() {
        return createdAt == null ? null : java.sql.Timestamp.valueOf(createdAt);
    }

    @PropertyName("createdAt")
    public void setCreatedAtDate(java.util.Date date) {
        this.createdAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
