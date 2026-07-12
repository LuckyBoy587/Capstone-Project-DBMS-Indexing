package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.AcademicSubjectRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicSubjectRecordRepository extends JpaRepository<AcademicSubjectRecord, Long> {

    List<AcademicSubjectRecord> findBySemesterRecord_SemesterRecordIdOrderBySubjectCodeAsc(Long semesterRecordId);

    default List<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(Long semesterRecordId) {
        return findBySemesterRecord_SemesterRecordIdOrderBySubjectCodeAsc(semesterRecordId);
    }

    List<AcademicSubjectRecord> findBySemesterRecord_SemesterRecordIdIn(Collection<Long> semesterRecordIds);

    default List<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdIn(Collection<Long> semesterRecordIds) {
        return findBySemesterRecord_SemesterRecordIdIn(semesterRecordIds);
    }

    List<AcademicSubjectRecord> findBySemesterRecord_SemesterRecordIdAndSemesterRecord_Student_StudentIdOrderBySubjectCodeAsc(Long semesterRecordId, Long studentId);

    default List<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(Long studentId, Long semesterRecordId) {
        if (semesterRecordId == null) return java.util.Collections.emptyList();
        if (studentId == null) {
            return findBySemesterRecord_SemesterRecordIdOrderBySubjectCodeAsc(semesterRecordId);
        } else {
            return findBySemesterRecord_SemesterRecordIdAndSemesterRecord_Student_StudentIdOrderBySubjectCodeAsc(semesterRecordId, studentId);
        }
    }

    Optional<AcademicSubjectRecord> findBySemesterRecord_SemesterRecordIdAndSubjectCode(Long semesterRecordId, String subjectCode);

    default Optional<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdAndSubjectCode(Long semesterRecordId, String subjectCode) {
        return findBySemesterRecord_SemesterRecordIdAndSubjectCode(semesterRecordId, subjectCode);
    }

    Optional<AcademicSubjectRecord> findBySemesterRecord_SemesterRecordIdAndSubjectCodeIgnoreCase(Long semesterRecordId, String subjectCode);

    default Optional<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdAndSubjectCodeIgnoreCase(Long semesterRecordId, String subjectCode) {
        return findBySemesterRecord_SemesterRecordIdAndSubjectCodeIgnoreCase(semesterRecordId, subjectCode);
    }

    void deleteBySemesterRecord_SemesterRecordId(Long semesterRecordId);

    void deleteBySemesterRecord_SemesterRecordIdAndSemesterRecord_Student_StudentId(Long semesterRecordId, Long studentId);

    default void deleteBySemesterRecordSemesterRecordId(Long semesterRecordId) {
        deleteBySemesterRecord_SemesterRecordId(semesterRecordId);
    }

    default void deleteBySemesterRecordSemesterRecordId(Long studentId, Long semesterRecordId) {
        if (semesterRecordId == null) return;
        if (studentId == null) {
            deleteBySemesterRecord_SemesterRecordId(semesterRecordId);
        } else {
            deleteBySemesterRecord_SemesterRecordIdAndSemesterRecord_Student_StudentId(semesterRecordId, studentId);
        }
    }
}
