package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.DriveRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriveRoundRepository extends JpaRepository<DriveRound, Long> {

    List<DriveRound> findByDrive_DriveIdOrderByRoundOrderAsc(Long driveId);

    default List<DriveRound> findByDriveDriveIdOrderByRoundOrderAsc(Long driveId) {
        return findByDrive_DriveIdOrderByRoundOrderAsc(driveId);
    }

    long countByDrive_DriveId(Long driveId);

    default long countByDriveDriveId(Long driveId) {
        return countByDrive_DriveId(driveId);
    }

    Optional<DriveRound> findByDrive_DriveIdAndRoundOrder(Long driveId, Integer roundOrder);

    default Optional<DriveRound> findByDriveDriveIdAndRoundOrder(Long driveId, Integer roundOrder) {
        return findByDrive_DriveIdAndRoundOrder(driveId, roundOrder);
    }

    Optional<DriveRound> findFirstByDrive_DriveIdOrderByRoundOrderAsc(Long driveId);

    default Optional<DriveRound> findFirstByDriveDriveIdOrderByRoundOrderAsc(Long driveId) {
        return findFirstByDrive_DriveIdOrderByRoundOrderAsc(driveId);
    }
}
