package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class AcademicMarkEntry {

    private Long markEntryId;
    private Long subjectRecordId;
    @Exclude
    private AcademicSubjectRecord subjectRecord; // reference helper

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
    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    public AcademicMarkEntry() {}

    @Exclude
    public AcademicSubjectRecord getSubjectRecord() {
        if (subjectRecord == null && subjectRecordId != null) {
            subjectRecord = new AcademicSubjectRecord();
            subjectRecord.setSubjectRecordId(subjectRecordId);
        }
        return subjectRecord;
    }

    @Exclude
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
