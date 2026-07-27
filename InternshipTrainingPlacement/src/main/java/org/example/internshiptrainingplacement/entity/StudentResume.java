package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "student_resumes")
public class StudentResume implements Persistable<Long> {

    @Id
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "student_id")
    private Student student;

    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String resumeDriveUrl;
    
    @Column(name = "parsed_resume_json", columnDefinition = "TEXT")
    private String parsedResumeJson;
    
    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNewEntry = true;

    public StudentResume() {}

    @Override
    public Long getId() {
        return studentId;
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

    public Student getStudent() {
        if (student == null && studentId != null) {
            student = new Student();
            student.setStudentId(studentId);
        }
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getStudentId();
        }
    }
}