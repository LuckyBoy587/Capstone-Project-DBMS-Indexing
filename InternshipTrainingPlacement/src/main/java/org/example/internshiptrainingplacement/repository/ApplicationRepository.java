package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByStudentStudentId(Long studentId, Pageable pageable);

    Page<Application> findByPlacementDriveDriveId(Long driveId, Pageable pageable);

    List<Application> findByPlacementDriveDriveIdOrderByAppliedAtDesc(Long driveId);

    Page<Application> findByPlacementDriveDriveIdAndStatus(Long driveId, String status, Pageable pageable);

    boolean existsByStudentStudentIdAndPlacementDriveDriveId(Long studentId, Long driveId);

    Optional<Application> findByApplicationIdAndStudentStudentId(Long applicationId, Long studentId);

    long countByStatus(String status);

    @Modifying
    @Query("UPDATE Application a SET a.status = 'rejected' WHERE a.placementDrive.driveId = :driveId AND a.status = 'pending_mentor_approval'")
    int bulkRejectPendingForDrive(@Param("driveId") Long driveId);
}
