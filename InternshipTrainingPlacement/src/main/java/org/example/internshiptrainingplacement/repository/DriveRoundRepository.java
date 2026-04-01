package org.example.internshiptrainingplacement.repository;

import java.util.List;
import org.example.internshiptrainingplacement.entity.DriveRound;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriveRoundRepository extends JpaRepository<DriveRound, Long> {

    List<DriveRound> findByDriveDriveIdOrderByRoundOrderAsc(Long driveId);

    long countByDriveDriveId(Long driveId);
}
