package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.SupervisorFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupervisorFeedbackRepository extends JpaRepository<SupervisorFeedback, Long> {

    Optional<SupervisorFeedback> findByFeedbackId(Long feedbackId);

    default Optional<SupervisorFeedback> findByApplicationApplicationId(Long applicationId) {
        return findById(applicationId);
    }
}
