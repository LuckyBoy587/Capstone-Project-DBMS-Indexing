package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "academic_subject_records")
public class AcademicSubjectRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long subjectRecordId;

    @Column(name = "semester_record_id", insertable = false, updatable = false)
    private Long semesterRecordId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semester_record_id", nullable = false)
    private AcademicSemesterRecord semesterRecord;

    private String subjectCode;
    private String subjectName;
    private String subjectType;
    private Integer credits;
    private String schemeName;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "subjectRecord", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private AcademicMarkEntry markEntry;

    public AcademicSubjectRecord() {}

    public AcademicSemesterRecord getSemesterRecord() {
        if (semesterRecord == null && semesterRecordId != null) {
            semesterRecord = new AcademicSemesterRecord();
            semesterRecord.setSemesterRecordId(semesterRecordId);
        }
        return semesterRecord;
    }

    public void setSemesterRecord(AcademicSemesterRecord semesterRecord) {
        this.semesterRecord = semesterRecord;
        if (semesterRecord != null) {
            this.semesterRecordId = semesterRecord.getSemesterRecordId();
        }
    }
}
