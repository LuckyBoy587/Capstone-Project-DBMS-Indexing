package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "academic_mark_entries")
public class AcademicMarkEntry implements Persistable<Long> {

    @Id
    private Long subjectRecordId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "subject_record_id")
    private AcademicSubjectRecord subjectRecord;

    private Long markEntryId;
    private Double cia1;
    private Double cia2;
    private Double practicalExam;
    private Double finalExam;

    private Boolean absentCia1 = false;
    private Boolean absentCia2 = false;
    private Boolean absentPractical = false;
    private Boolean absentFinal = false;

    private String remarks;
    private Double subjectTotal = 0.0;
    private String enteredBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNewEntry = true;

    public AcademicMarkEntry() {}

    @Override
    public Long getId() {
        return subjectRecordId;
    }

    @Override
    public boolean isNew() {
        return isNewEntry;
    }

    @PostLoad
    @PrePersist
    public void markNotNew() {
        this.isNewEntry = false;
    }

    public AcademicSubjectRecord getSubjectRecord() {
        if (subjectRecord == null && subjectRecordId != null) {
            subjectRecord = new AcademicSubjectRecord();
            subjectRecord.setSubjectRecordId(subjectRecordId);
        }
        return subjectRecord;
    }

    public void setSubjectRecord(AcademicSubjectRecord subjectRecord) {
        this.subjectRecord = subjectRecord;
        if (subjectRecord != null) {
            this.subjectRecordId = subjectRecord.getSubjectRecordId();
        }
    }

    public BigDecimal getCia1() { return cia1 == null ? null : BigDecimal.valueOf(cia1); }
    public void setCia1(BigDecimal val) { this.cia1 = val == null ? null : val.doubleValue(); }

    public BigDecimal getCia2() { return cia2 == null ? null : BigDecimal.valueOf(cia2); }
    public void setCia2(BigDecimal val) { this.cia2 = val == null ? null : val.doubleValue(); }

    public BigDecimal getPracticalExam() { return practicalExam == null ? null : BigDecimal.valueOf(practicalExam); }
    public void setPracticalExam(BigDecimal val) { this.practicalExam = val == null ? null : val.doubleValue(); }

    public BigDecimal getFinalExam() { return finalExam == null ? null : BigDecimal.valueOf(finalExam); }
    public void setFinalExam(BigDecimal val) { this.finalExam = val == null ? null : val.doubleValue(); }

    public BigDecimal getSubjectTotal() { return subjectTotal == null ? null : BigDecimal.valueOf(subjectTotal); }
    public void setSubjectTotal(BigDecimal val) { this.subjectTotal = val == null ? null : val.doubleValue(); }
}
