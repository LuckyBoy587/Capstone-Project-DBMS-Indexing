package org.example.internshiptrainingplacement.entity;

import com.google.cloud.firestore.annotation.Exclude;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
public class AcademicMarkAuditLog {

    private Long auditId;
    private Long semesterRecordId;
    @Exclude
    private AcademicSemesterRecord semesterRecord; // reference helper

    private Long subjectRecordId;
    @Exclude
    private AcademicSubjectRecord subjectRecord; // reference helper

    private String action;
    private String actorEmail;
    
    // Store JSON as String payload
    private String oldPayload;
    private String newPayload;
    
    @Exclude
    private LocalDateTime createdAt;

    public AcademicMarkAuditLog() {}

    @Exclude
    public AcademicSemesterRecord getSemesterRecord() {
        if (semesterRecord == null && semesterRecordId != null) {
            semesterRecord = new AcademicSemesterRecord();
            semesterRecord.setSemesterRecordId(semesterRecordId);
        }
        return semesterRecord;
    }

    @Exclude
    public void setSemesterRecord(AcademicSemesterRecord record) {
        this.semesterRecord = record;
        if (record != null) {
            this.semesterRecordId = record.getSemesterRecordId();
        }
    }

    @Exclude
    public AcademicSubjectRecord getSubjectRecord() {
        if (subjectRecord == null && subjectRecordId != null) {
            subjectRecord = new AcademicSubjectRecord();
            subjectRecord.setSubjectRecordId(subjectRecordId);
        }
        return subjectRecord;
    }

    @Exclude
    public void setSubjectRecord(AcademicSubjectRecord record) {
        this.subjectRecord = record;
        if (record != null) {
            this.subjectRecordId = record.getSubjectRecordId();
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

    @PropertyName("createdAt")
    public java.util.Date getCreatedAtDate() {
        return createdAt == null ? null : java.sql.Timestamp.valueOf(createdAt);
    }

    @PropertyName("createdAt")
    public void setCreatedAtDate(java.util.Date date) {
        this.createdAt = date == null ? null : new java.sql.Timestamp(date.getTime()).toLocalDateTime();
    }
}
