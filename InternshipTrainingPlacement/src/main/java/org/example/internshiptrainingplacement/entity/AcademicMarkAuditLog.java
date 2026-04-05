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
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ACADEMIC_MARK_AUDIT_LOG")
@Getter
@Setter
public class AcademicMarkAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_record_id", nullable = false)
    private AcademicSemesterRecord semesterRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_record_id")
    private AcademicSubjectRecord subjectRecord;

    @Column(name = "action", nullable = false, length = 50)
    private String action;

    @Column(name = "actor_email", nullable = false, length = 150)
    private String actorEmail;

    @Column(name = "old_payload")
    private String oldPayload;

    @Column(name = "new_payload")
    private String newPayload;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
