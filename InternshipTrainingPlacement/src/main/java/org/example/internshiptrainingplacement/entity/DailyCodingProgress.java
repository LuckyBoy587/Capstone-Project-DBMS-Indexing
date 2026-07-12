package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "daily_coding_progresses")
public class DailyCodingProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long progressId;
    
    @Column(name = "account_id", insertable = false, updatable = false)
    private Long accountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = true)
    private LeetCodeAccount account;

    @Column(name = "student_id", insertable = false, updatable = false)
    private Long studentId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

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
    private LocalDateTime createdAt;

    public DailyCodingProgress() {}

    public Student getStudent() {
        if (student == null && studentId != null) {
            student = new Student();
            student.setStudentId(studentId);
        }
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getStudentId();
        }
    }

    public LeetCodeAccount getAccount() {
        if (account == null && accountId != null) {
            account = new LeetCodeAccount();
            account.setAccountId(accountId);
        }
        return account;
    }

    public void setAccount(LeetCodeAccount account) {
        this.account = account;
        if (account != null) {
            this.accountId = account.getAccountId();
        }
    }

    public String getProgressDateStr() {
        return progressDate == null ? null : progressDate.toString();
    }

    public void setProgressDateStr(String str) {
        this.progressDate = str == null ? null : LocalDate.parse(str);
    }
}
