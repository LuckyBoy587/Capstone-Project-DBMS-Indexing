package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Persistable;
import java.time.LocalDateTime;

import org.hibernate.annotations.Type;

@Getter
@Setter
@Entity
@Table(name = "student_vectors")
public class StudentVector implements Persistable<Long> {

    @Id
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(name = "embedding_text", columnDefinition = "TEXT", nullable = false)
    private String embeddingText;

    @Type(VectorUserType.class)
    @Column(name = "embedding", columnDefinition = "vector(384)", nullable = false)
    private float[] embedding;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNewEntry = true;

    public StudentVector() {}

    public StudentVector(Student student, String embeddingText, float[] embedding) {
        this.student = student;
        this.studentId = student != null ? student.getStudentId() : null;
        this.embeddingText = embeddingText;
        this.embedding = embedding;
        this.updatedAt = LocalDateTime.now();
    }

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
}
