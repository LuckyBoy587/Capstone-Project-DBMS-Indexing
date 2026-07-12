package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "academic_mark_audit_logs")
public class AcademicMarkAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long auditId;

    @Column(name = "semester_record_id", insertable = false, updatable = false)
    private Long semesterRecordId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semester_record_id")
    private AcademicSemesterRecord semesterRecord;

    @Column(name = "subject_record_id", insertable = false, updatable = false)
    private Long subjectRecordId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_record_id")
    private AcademicSubjectRecord subjectRecord;

    private String action;
    private String actorEmail;
    
    // Store JSON as String payload
    @Column(length = 2000)
    private String oldPayload;
    @Column(length = 2000)
    private String newPayload;
    
    private LocalDateTime createdAt;

    public AcademicMarkAuditLog() {}

    public AcademicSemesterRecord getSemesterRecord() {
        if (semesterRecord == null && semesterRecordId != null) {
            semesterRecord = new AcademicSemesterRecord();
            semesterRecord.setSemesterRecordId(semesterRecordId);
        }
        return semesterRecord;
    }

    public void setSemesterRecord(AcademicSemesterRecord record) {
        this.semesterRecord = record;
        if (record != null) {
            this.semesterRecordId = record.getSemesterRecordId();
        }
    }

    public AcademicSubjectRecord getSubjectRecord() {
        if (subjectRecord == null && subjectRecordId != null) {
            subjectRecord = new AcademicSubjectRecord();
            subjectRecord.setSubjectRecordId(subjectRecordId);
        }
        return subjectRecord;
    }

    public void setSubjectRecord(AcademicSubjectRecord record) {
        this.subjectRecord = record;
        if (record != null) {
            this.subjectRecordId = record.getSubjectRecordId();
        }
    }
}
