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
@Table(name = "job_vectors")
public class JobVector implements Persistable<Long> {

    @Id
    @Column(name = "drive_id")
    private Long driveId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "drive_id")
    private PlacementDrive drive;

    @Column(name = "embedding_text", columnDefinition = "TEXT", nullable = false)
    private String embeddingText;

    @Type(VectorUserType.class)
    @Column(name = "embedding", columnDefinition = "vector(384)", nullable = false)
    private float[] embedding;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNewEntry = true;

    public JobVector() {}

    public JobVector(PlacementDrive drive, String embeddingText, float[] embedding) {
        this.drive = drive;
        this.driveId = drive != null ? drive.getDriveId() : null;
        this.embeddingText = embeddingText;
        this.embedding = embedding;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public Long getId() {
        return driveId;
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
