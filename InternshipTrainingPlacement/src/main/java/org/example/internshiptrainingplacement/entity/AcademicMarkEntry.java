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
@Table(name = "ACADEMIC_MARK_ENTRY")
@Getter
@Setter
public class AcademicMarkEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mark_entry_id")
    private Long markEntryId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_record_id", nullable = false)
    private AcademicSubjectRecord subjectRecord;

    @Column(name = "cia1", precision = 5, scale = 2)
    private BigDecimal cia1;

    @Column(name = "cia2", precision = 5, scale = 2)
    private BigDecimal cia2;

    @Column(name = "practical_exam", precision = 5, scale = 2)
    private BigDecimal practicalExam;

    @Column(name = "final_exam", precision = 5, scale = 2)
    private BigDecimal finalExam;

    @Column(name = "absent_cia1", nullable = false)
    private Boolean absentCia1 = false;

    @Column(name = "absent_cia2", nullable = false)
    private Boolean absentCia2 = false;

    @Column(name = "absent_practical", nullable = false)
    private Boolean absentPractical = false;

    @Column(name = "absent_final", nullable = false)
    private Boolean absentFinal = false;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "subject_total", nullable = false, precision = 5, scale = 2)
    private BigDecimal subjectTotal;

    @Column(name = "entered_by", nullable = false, length = 150)
    private String enteredBy;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
