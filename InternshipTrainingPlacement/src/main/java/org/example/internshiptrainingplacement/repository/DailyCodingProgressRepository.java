package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyCodingProgressRepository extends JpaRepository<DailyCodingProgress, Long> {

    Optional<DailyCodingProgress> findByAccount_StudentIdAndProgressDate(Long accountId, LocalDate progressDate);

    default Optional<DailyCodingProgress> findByAccountAccountIdAndProgressDate(Long accountId, LocalDate progressDate) {
        return findByAccount_StudentIdAndProgressDate(accountId, progressDate);
    }

    Optional<DailyCodingProgress> findByStudent_StudentIdAndProgressDate(Long studentId, LocalDate progressDate);

    default Optional<DailyCodingProgress> findByStudentStudentIdAndProgressDate(Long studentId, LocalDate progressDate) {
        return findByStudent_StudentIdAndProgressDate(studentId, progressDate);
    }

    Optional<DailyCodingProgress> findTopByStudent_StudentIdOrderByProgressDateDesc(Long studentId);

    default Optional<DailyCodingProgress> findTopByStudentStudentIdOrderByProgressDateDesc(Long studentId) {
        return findTopByStudent_StudentIdOrderByProgressDateDesc(studentId);
    }

    long countByStudent_StudentIdAndProgressDateBetweenAndProblemsSolvedTodayGreaterThan(
            Long studentId, LocalDate fromDate, LocalDate toDate, Integer minSolvedToday);

    default long countByStudentStudentIdAndProgressDateBetweenAndProblemsSolvedTodayGreaterThan(
            Long studentId, LocalDate fromDate, LocalDate toDate, Integer minSolvedToday) {
        return countByStudent_StudentIdAndProgressDateBetweenAndProblemsSolvedTodayGreaterThan(studentId, fromDate, toDate, minSolvedToday);
    }

    List<DailyCodingProgress> findByStudent_StudentIdAndProgressDateBetweenOrderByProgressDateAsc(
            Long studentId, LocalDate fromDate, LocalDate toDate);

    default List<DailyCodingProgress> findByStudentStudentIdAndProgressDateBetweenOrderByProgressDateAsc(
            Long studentId, LocalDate fromDate, LocalDate toDate) {
        return findByStudent_StudentIdAndProgressDateBetweenOrderByProgressDateAsc(studentId, fromDate, toDate);
    }

    Page<DailyCodingProgress> findByStudent_StudentIdOrderByProgressDateDesc(Long studentId, Pageable pageable);

    default Page<DailyCodingProgress> findByStudentStudentIdOrderByProgressDateDesc(Long studentId, Pageable pageable) {
        return findByStudent_StudentIdOrderByProgressDateDesc(studentId, pageable);
    }
}
