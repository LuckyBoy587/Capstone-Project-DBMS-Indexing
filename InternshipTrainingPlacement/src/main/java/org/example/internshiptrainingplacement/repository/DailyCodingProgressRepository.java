package org.example.internshiptrainingplacement.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyCodingProgressRepository extends JpaRepository<DailyCodingProgress, Long> {

    Optional<DailyCodingProgress> findByAccountAccountIdAndProgressDate(Long accountId, LocalDate progressDate);

    Optional<DailyCodingProgress> findByStudentStudentIdAndProgressDate(Long studentId, LocalDate progressDate);

    Optional<DailyCodingProgress> findTopByStudentStudentIdOrderByProgressDateDesc(Long studentId);

    long countByStudentStudentIdAndProgressDateBetweenAndProblemsSolvedTodayGreaterThan(Long studentId,
                                                                                        LocalDate fromDate,
                                                                                        LocalDate toDate,
                                                                                        Integer minSolvedToday);

    List<DailyCodingProgress> findByStudentStudentIdAndProgressDateBetweenOrderByProgressDateAsc(Long studentId,
                                                                                                  LocalDate fromDate,
                                                                                                  LocalDate toDate);

    Page<DailyCodingProgress> findByStudentStudentIdOrderByProgressDateDesc(Long studentId, Pageable pageable);
}
