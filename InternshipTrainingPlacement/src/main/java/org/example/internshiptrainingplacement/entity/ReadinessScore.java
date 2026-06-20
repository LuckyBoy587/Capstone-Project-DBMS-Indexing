package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class ReadinessScore {

    private Long scoreId;
    private Long studentId;
    @Exclude
    private Student student; // reference helper

    private Double totalScore;
    private Double dsaScore;
    private Double consistencyScore;
    private Double academicScore;
    private Double skillScore;
    private String scoreFormulaVersion = "v1.3 (PRI)";
    @Exclude
    private LocalDateTime computedAt;

    public ReadinessScore() {}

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

    public BigDecimal getTotalScore() {
        return totalScore == null ? null : BigDecimal.valueOf(totalScore);
    }

    public void setTotalScore(BigDecimal score) {
        this.totalScore = score == null ? null : score.doubleValue();
    }

    public BigDecimal getDsaScore() {
        return dsaScore == null ? null : BigDecimal.valueOf(dsaScore);
    }

    public void setDsaScore(BigDecimal score) {
        this.dsaScore = score == null ? null : score.doubleValue();
    }

    public BigDecimal getConsistencyScore() {
        return consistencyScore == null ? null : BigDecimal.valueOf(consistencyScore);
    }

    public void setConsistencyScore(BigDecimal score) {
        this.consistencyScore = score == null ? null : score.doubleValue();
    }

    public BigDecimal getAcademicScore() {
        return academicScore == null ? null : BigDecimal.valueOf(academicScore);
    }

    public void setAcademicScore(BigDecimal score) {
        this.academicScore = score == null ? null : score.doubleValue();
    }

    public BigDecimal getSkillScore() {
        return skillScore == null ? null : BigDecimal.valueOf(skillScore);
    }

    public void setSkillScore(BigDecimal score) {
        this.skillScore = score == null ? null : score.doubleValue();
    }

    @Exclude
    public LocalDateTime getComputedAt() {
        return computedAt;
    }

    @Exclude
    public void setComputedAt(LocalDateTime computedAt) {
        this.computedAt = computedAt;
    }

    @PropertyName("computedAt")
    public java.util.Date getComputedAtDate() {
        return computedAt == null ? null : java.sql.Timestamp.valueOf(computedAt);
    }

    @PropertyName("computedAt")
    public void setComputedAtDate(java.util.Date date) {
        this.computedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
