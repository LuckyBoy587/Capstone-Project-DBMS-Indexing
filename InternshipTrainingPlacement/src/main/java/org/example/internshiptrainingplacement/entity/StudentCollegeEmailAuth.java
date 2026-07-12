package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;

@Getter
@Setter
@Entity
@Table(name = "student_college_email_auths")
public class StudentCollegeEmailAuth implements Persistable<Long> {

    @Id
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "student_id")
    private Student student;

    private String collegeEmail;
    private String googleSub;
    private String updatedAt;

    @Transient
    private boolean isNewEntry = true;

    public StudentCollegeEmailAuth() {}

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
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
        if (student != null) {
            this.studentId = student.getStudentId();
        }
    }
}
