package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByStudentStudentId(Long studentId, Pageable pageable);

    Page<Application> findByPlacementDriveDriveId(Long driveId, Pageable pageable);

    Page<Application> findByPlacementDriveDriveIdAndStatus(Long driveId, String status, Pageable pageable);

    boolean existsByStudentStudentIdAndPlacementDriveDriveId(Long studentId, Long driveId);

    Optional<Application> findByApplicationIdAndStudentStudentId(Long applicationId, Long studentId);

    long countByStatus(String status);
}
