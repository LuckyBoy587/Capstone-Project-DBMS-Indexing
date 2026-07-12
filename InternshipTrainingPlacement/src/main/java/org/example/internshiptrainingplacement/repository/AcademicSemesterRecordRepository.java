package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.AcademicSemesterRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicSemesterRecordRepository extends JpaRepository<AcademicSemesterRecord, Long> {

    Optional<AcademicSemesterRecord> findByStudent_StudentIdAndSemesterNoAndAcademicYear(
            Long studentId, Integer semesterNo, Integer academicYear);

    default Optional<AcademicSemesterRecord> findByStudentStudentIdAndSemesterNoAndAcademicYear(
            Long studentId, Integer semesterNo, Integer academicYear) {
        return findByStudent_StudentIdAndSemesterNoAndAcademicYear(studentId, semesterNo, academicYear);
    }

    List<AcademicSemesterRecord> findByStudent_StudentIdInAndSemesterNoAndAcademicYear(
            Collection<Long> studentIds, Integer semesterNo, Integer academicYear);

    default List<AcademicSemesterRecord> findByStudentStudentIdInAndSemesterNoAndAcademicYear(
            Collection<Long> studentIds, Integer semesterNo, Integer academicYear) {
        return findByStudent_StudentIdInAndSemesterNoAndAcademicYear(studentIds, semesterNo, academicYear);
    }

    List<AcademicSemesterRecord> findByStudent_StudentIdOrderByAcademicYearDescSemesterNoDesc(Long studentId);

    default List<AcademicSemesterRecord> findByStudentStudentIdOrderByAcademicYearDescSemesterNoDesc(Long studentId) {
        return findByStudent_StudentIdOrderByAcademicYearDescSemesterNoDesc(studentId);
    }

    List<AcademicSemesterRecord> findByStudent_StudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(
            Long studentId, Collection<String> statuses);

    default List<AcademicSemesterRecord> findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(
            Long studentId, Collection<String> statuses) {
        return findByStudent_StudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(studentId, statuses);
    }

    Optional<AcademicSemesterRecord> findByStudent_StudentIdAndSemesterNoAndAcademicYearAndStatusIn(
            Long studentId, Integer semesterNo, Integer academicYear, Collection<String> statuses);

    default Optional<AcademicSemesterRecord> findByStudentStudentIdAndSemesterNoAndAcademicYearAndStatusIn(
            Long studentId, Integer semesterNo, Integer academicYear, Collection<String> statuses) {
        return findByStudent_StudentIdAndSemesterNoAndAcademicYearAndStatusIn(studentId, semesterNo, academicYear, statuses);
    }

    Optional<AcademicSemesterRecord> findTopByStudent_StudentIdAndSemesterNoAndStatusInOrderByAcademicYearDescSemesterRecordIdDesc(
            Long studentId, Integer semesterNo, Collection<String> statuses);

    default Optional<AcademicSemesterRecord> findTopByStudentStudentIdAndSemesterNoAndStatusInOrderByAcademicYearDescSemesterRecordIdDesc(
            Long studentId, Integer semesterNo, Collection<String> statuses) {
        return findTopByStudent_StudentIdAndSemesterNoAndStatusInOrderByAcademicYearDescSemesterRecordIdDesc(studentId, semesterNo, statuses);
    }
}
