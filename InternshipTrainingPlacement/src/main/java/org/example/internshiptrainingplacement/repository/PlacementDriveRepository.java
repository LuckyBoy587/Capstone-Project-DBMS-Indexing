package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.DriveStatus;
import org.example.internshiptrainingplacement.entity.PlacementDrive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {

    Page<PlacementDrive> findByStatus(DriveStatus status, Pageable pageable);

    Page<PlacementDrive> findByCompany_CompanyId(Long companyId, Pageable pageable);

    default Page<PlacementDrive> findByCompanyCompanyId(Long companyId, Pageable pageable) {
        return findByCompany_CompanyId(companyId, pageable);
    }

    @Query("SELECT d FROM PlacementDrive d WHERE d.isPublished = true AND d.status = org.example.internshiptrainingplacement.entity.DriveStatus.PUBLISHED AND (d.applicationDeadline IS NULL OR d.applicationDeadline > :now)")
    Page<PlacementDrive> findActivePublishedDrives(@Param("now") LocalDateTime now, Pageable pageable);

    default Page<PlacementDrive> findActivePublishedDrives(Pageable pageable) {
        return findActivePublishedDrives(LocalDateTime.now(), pageable);
    }

    @Query("SELECT d FROM PlacementDrive d WHERE d.isPublished = true AND d.status = org.example.internshiptrainingplacement.entity.DriveStatus.PUBLISHED AND (d.applicationDeadline IS NULL OR d.applicationDeadline > :now) AND NOT EXISTS (SELECT r FROM DriveRound r WHERE r.drive.driveId = d.driveId)")
    List<PlacementDrive> findOpenStudentEligibleDriveCandidates(@Param("now") LocalDateTime now);

    default List<PlacementDrive> findOpenStudentEligibleDriveCandidates() {
        return findOpenStudentEligibleDriveCandidates(LocalDateTime.now());
    }

    long countByStatus(DriveStatus status);
}
