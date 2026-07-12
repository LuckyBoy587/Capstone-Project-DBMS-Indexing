package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "readiness_scores")
public class ReadinessScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scoreId;

    @Column(name = "student_id", insertable = false, updatable = false)
    private Long studentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    private Double totalScore;
    private Double dsaScore;
    private Double consistencyScore;
    private Double academicScore;
    private Double skillScore;
    private String scoreFormulaVersion = "v1.3 (PRI)";
    private LocalDateTime computedAt;

    public ReadinessScore() {}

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
}
