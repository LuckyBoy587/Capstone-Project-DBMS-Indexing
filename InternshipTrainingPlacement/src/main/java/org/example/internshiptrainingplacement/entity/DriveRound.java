package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "drive_rounds")
public class DriveRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roundId;

    @Column(name = "drive_id", insertable = false, updatable = false)
    private Long driveId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drive_id", nullable = false)
    private PlacementDrive drive;

    private String roundName;
    @Enumerated(EnumType.STRING)
    private RoundType roundType;
    private Integer roundOrder = 0;

    private LocalDateTime scheduledAt;
    private String venueOrLink;
    private String instructions;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DriveRound() {}

    public PlacementDrive getDrive() {
        if (drive == null && driveId != null) {
            drive = new PlacementDrive();
            drive.setDriveId(driveId);
        }
        return drive;
    }

    public void setDrive(PlacementDrive drive) {
        this.drive = drive;
        if (drive != null) {
            this.driveId = drive.getDriveId();
        }
    }
}
