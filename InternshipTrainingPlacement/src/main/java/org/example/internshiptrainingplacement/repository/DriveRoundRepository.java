package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.DriveRound;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriveRoundRepository extends JpaRepository<DriveRound, Long> {

    List<DriveRound> findByDriveDriveIdOrderByRoundOrderAsc(Long driveId);

    long countByDriveDriveId(Long driveId);

    Optional<DriveRound> findByDriveDriveIdAndRoundOrder(Long driveId, Integer roundOrder);

    Optional<DriveRound> findFirstByDriveDriveIdOrderByRoundOrderAsc(Long driveId);
}
