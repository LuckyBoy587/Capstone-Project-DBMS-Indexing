package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class AcademicSubjectRecord {

    private Long subjectRecordId;
    private Long semesterRecordId;
    @Exclude
    private AcademicSemesterRecord semesterRecord; // reference helper

    private String subjectCode;
    private String subjectName;
    private String subjectType;
    private Integer credits;
    private String schemeName;
    @Exclude
    private LocalDateTime createdAt;
    @Exclude
    private LocalDateTime updatedAt;

    // Embedded 1:1 structure
    private AcademicMarkEntry markEntry;

    public AcademicSubjectRecord() {}

    @Exclude
    public AcademicSemesterRecord getSemesterRecord() {
        if (semesterRecord == null && semesterRecordId != null) {
            semesterRecord = new AcademicSemesterRecord();
            semesterRecord.setSemesterRecordId(semesterRecordId);
        }
        return semesterRecord;
    }

    @Exclude
    public void setSemesterRecord(AcademicSemesterRecord semesterRecord) {
        this.semesterRecord = semesterRecord;
        if (semesterRecord != null) {
            this.semesterRecordId = semesterRecord.getSemesterRecordId();
        }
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
