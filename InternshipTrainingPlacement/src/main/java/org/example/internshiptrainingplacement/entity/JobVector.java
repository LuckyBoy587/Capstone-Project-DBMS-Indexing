package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "job_vectors")
public class JobVector {

    @Id
    @Column(name = "drive_id")
    private Long driveId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "drive_id")
    private PlacementDrive drive;

    @Column(name = "embedding_text", columnDefinition = "TEXT", nullable = false)
    private String embeddingText;

    @Column(name = "embedding", columnDefinition = "vector(384)", nullable = false)
    private float[] embedding;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public JobVector() {}

    public JobVector(PlacementDrive drive, String embeddingText, float[] embedding) {
        this.drive = drive;
        this.driveId = drive != null ? drive.getDriveId() : null;
        this.embeddingText = embeddingText;
        this.embedding = embedding;
        this.updatedAt = LocalDateTime.now();
    }
}
