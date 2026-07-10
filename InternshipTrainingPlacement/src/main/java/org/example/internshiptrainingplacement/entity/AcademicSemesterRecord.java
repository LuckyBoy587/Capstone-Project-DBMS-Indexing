package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class AcademicSemesterRecord {

    private Long semesterRecordId;
    private Long studentId;
    @Exclude
    private Student student; // reference helper

    private Integer semesterNo;
    private Integer academicYear;
    private String regulation;
    private String schemeName;
    private String status = "draft";

    private Double totalMarks = 0.0;
    private Integer totalCredits = 0;
    private Double academicScore = 0.0;

    private String publishedBy;
    @Exclude
    private LocalDateTime publishedAt;
    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    public AcademicSemesterRecord() {}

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

    @Exclude
    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    @Exclude
    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    @Exclude
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Exclude
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Exclude
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Exclude
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PropertyName("publishedAt")
    public java.util.Date getPublishedAtDate() {
        return publishedAt == null ? null : java.sql.Timestamp.valueOf(publishedAt);
    }

    @PropertyName("publishedAt")
    public void setPublishedAtDate(java.util.Date date) {
        this.publishedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }

    @PropertyName("createdAt")
    public java.util.Date getCreatedAtDate() {
        return createdAt == null ? null : java.sql.Timestamp.valueOf(createdAt);
    }

    @PropertyName("createdAt")
    public void setCreatedAtDate(java.util.Date date) {
        this.createdAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }

    @PropertyName("updatedAt")
    public java.util.Date getUpdatedAtDate() {
        return updatedAt == null ? null : java.sql.Timestamp.valueOf(updatedAt);
    }

    @PropertyName("updatedAt")
    public void setUpdatedAtDate(java.util.Date date) {
        this.updatedAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
