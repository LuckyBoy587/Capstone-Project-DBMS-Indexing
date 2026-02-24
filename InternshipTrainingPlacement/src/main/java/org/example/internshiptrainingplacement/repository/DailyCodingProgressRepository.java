package org.example.internshiptrainingplacement.repository;

import java.time.LocalDate;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyCodingProgressRepository extends JpaRepository<DailyCodingProgress, Long> {

    Optional<DailyCodingProgress> findByAccountAccountIdAndProgressDate(Long accountId, LocalDate progressDate);

    Optional<DailyCodingProgress> findByStudentStudentIdAndProgressDate(Long studentId, LocalDate progressDate);

    Optional<DailyCodingProgress> findTopByStudentStudentIdOrderByProgressDateDesc(Long studentId);
}