package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByStudent_StudentId(Long studentId, Pageable pageable);

    default Page<Application> findByStudentStudentId(Long studentId, Pageable pageable) {
        return findByStudent_StudentId(studentId, pageable);
    }

    Page<Application> findByPlacementDrive_DriveId(Long driveId, Pageable pageable);

    default Page<Application> findByPlacementDriveDriveId(Long driveId, Pageable pageable) {
        return findByPlacementDrive_DriveId(driveId, pageable);
    }

    List<Application> findByPlacementDrive_DriveIdOrderByAppliedAtDesc(Long driveId);

    default List<Application> findByPlacementDriveDriveIdOrderByAppliedAtDesc(Long driveId) {
        return findByPlacementDrive_DriveIdOrderByAppliedAtDesc(driveId);
    }

    Page<Application> findByPlacementDrive_DriveIdAndStatus(Long driveId, String status, Pageable pageable);

    default Page<Application> findByPlacementDriveDriveIdAndStatus(Long driveId, String status, Pageable pageable) {
        return findByPlacementDrive_DriveIdAndStatus(driveId, status, pageable);
    }

    boolean existsByStudent_StudentIdAndPlacementDrive_DriveId(Long studentId, Long driveId);

    default boolean existsByStudentStudentIdAndPlacementDriveDriveId(Long studentId, Long driveId) {
        return existsByStudent_StudentIdAndPlacementDrive_DriveId(studentId, driveId);
    }

    Optional<Application> findByApplicationIdAndStudent_StudentId(Long applicationId, Long studentId);

    default Optional<Application> findByApplicationIdAndStudentStudentId(Long applicationId, Long studentId) {
        return findByApplicationIdAndStudent_StudentId(applicationId, studentId);
    }

    long countByStatus(String status);

    @Modifying
    @Query("UPDATE Application a SET a.status = 'rejected' WHERE a.placementDrive.driveId = :driveId AND a.status = 'pending_mentor_approval'")
    int bulkRejectPendingForDrive(@Param("driveId") Long driveId);
}
