package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "academic_semester_records")
public class AcademicSemesterRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long semesterRecordId;

    @Column(name = "student_id", insertable = false, updatable = false)
    private Long studentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    private Integer semesterNo;
    private Integer academicYear;
    private String regulation;
    private String schemeName;
    private String status = "draft";

    private Double totalMarks = 0.0;
    private Integer totalCredits = 0;
    private Double academicScore = 0.0;

    private String publishedBy;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AcademicSemesterRecord() {}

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

    public BigDecimal getTotalMarks() {
        return totalMarks == null ? null : BigDecimal.valueOf(totalMarks);
    }

    public void setTotalMarks(BigDecimal val) {
        this.totalMarks = val == null ? null : val.doubleValue();
    }

    public BigDecimal getAcademicScore() {
        return academicScore == null ? null : BigDecimal.valueOf(academicScore);
    }

    public void setAcademicScore(BigDecimal val) {
        this.academicScore = val == null ? null : val.doubleValue();
    }
}
