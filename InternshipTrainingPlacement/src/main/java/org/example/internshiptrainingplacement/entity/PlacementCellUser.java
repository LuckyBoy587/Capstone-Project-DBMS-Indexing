package org.example.internshiptrainingplacement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "placement_cell_users")
public class PlacementCellUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long placementUserId;
    private String fullName;
    private String email;
    private String passwordHash;
    private Boolean isActive = true;
    private LocalDateTime createdAt;

    public PlacementCellUser() {}
}
