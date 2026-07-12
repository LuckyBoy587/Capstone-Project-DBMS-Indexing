package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "leetcode_accounts")
public class LeetCodeAccount implements Persistable<Long> {

    @Id
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "student_id")
    private Student student;

    private Long accountId;
    private String leetcodeUsername;
    private Boolean isVerified = false;
    private Integer totalSolvedCache = 0;
    private LocalDateTime lastSyncedAt;
    private LocalDateTime createdAt;

    @Transient
    private boolean isNewEntry = true;

    public LeetCodeAccount() {}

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
