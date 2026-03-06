package org.example.internshiptrainingplacement.repository;

import java.util.Optional;
import org.example.internshiptrainingplacement.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByStudentStudentId(Long studentId, Pageable pageable);

    Optional<Application> findByApplicationIdAndStudentStudentId(Long applicationId, Long studentId);

    boolean existsByStudentStudentIdAndOpportunityOpportunityId(Long studentId, Long opportunityId);
}
