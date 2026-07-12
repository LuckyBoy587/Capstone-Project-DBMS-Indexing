package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.AcademicMarkAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AcademicMarkAuditLogRepository extends JpaRepository<AcademicMarkAuditLog, Long> {
}
