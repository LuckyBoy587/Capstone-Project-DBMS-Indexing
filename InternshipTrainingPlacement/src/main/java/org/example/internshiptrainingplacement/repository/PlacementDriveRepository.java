package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {

    Page<PlacementDrive> findByStatus(DriveStatus status, Pageable pageable);

    Page<PlacementDrive> findByCompanyCompanyId(Long companyId, Pageable pageable);

    @Query("SELECT d FROM PlacementDrive d WHERE d.isPublished = true AND d.status = 'PUBLISHED' " +
           "AND (d.applicationDeadline IS NULL OR d.applicationDeadline > CURRENT_TIMESTAMP)")
    Page<PlacementDrive> findActivePublishedDrives(Pageable pageable);

    long countByStatus(DriveStatus status);
}
