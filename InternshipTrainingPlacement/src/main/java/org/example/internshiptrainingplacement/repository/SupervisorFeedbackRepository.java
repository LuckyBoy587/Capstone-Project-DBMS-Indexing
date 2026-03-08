package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.SupervisorFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupervisorFeedbackRepository extends JpaRepository<SupervisorFeedback, Long> {
}
