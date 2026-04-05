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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ACADEMIC_SEMESTER_RECORD")
@Getter
@Setter
public class AcademicSemesterRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "semester_record_id")
    private Long semesterRecordId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "semester_no", nullable = false)
    private Integer semesterNo;

    @Column(name = "academic_year", nullable = false)
    private Integer academicYear;

    @Column(name = "regulation", length = 30)
    private String regulation;

    @Column(name = "scheme_name", nullable = false, length = 80)
    private String schemeName;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "total_marks", nullable = false, precision = 8, scale = 2)
    private BigDecimal totalMarks;

    @Column(name = "total_credits", nullable = false)
    private Integer totalCredits;

    @Column(name = "academic_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal academicScore;

    @Column(name = "published_by", length = 150)
    private String publishedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
