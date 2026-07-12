package org.example.internshiptrainingplacement.repository;

import org.example.internshiptrainingplacement.entity.AcademicMarkEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicMarkEntryRepository extends JpaRepository<AcademicMarkEntry, Long> {

    default Optional<AcademicMarkEntry> findBySubjectRecordSubjectRecordId(Long subjectRecordId) {
        return findById(subjectRecordId);
    }

    List<AcademicMarkEntry> findBySubjectRecord_SubjectRecordIdIn(Collection<Long> subjectRecordIds);

    default List<AcademicMarkEntry> findBySubjectRecordSubjectRecordIdIn(Collection<Long> subjectRecordIds) {
        return findBySubjectRecord_SubjectRecordIdIn(subjectRecordIds);
    }

    List<AcademicMarkEntry> findBySubjectRecord_SemesterRecord_SemesterRecordId(Long semesterRecordId);

    default List<AcademicMarkEntry> findBySubjectRecordSemesterRecordSemesterRecordId(Long semesterRecordId) {
        return findBySubjectRecord_SemesterRecord_SemesterRecordId(semesterRecordId);
    }

    List<AcademicMarkEntry> findBySubjectRecord_SemesterRecord_SemesterRecordIdOrderBySubjectRecord_SubjectCodeAsc(Long semesterRecordId);

    List<AcademicMarkEntry> findBySubjectRecord_SemesterRecord_SemesterRecordIdAndSubjectRecord_SemesterRecord_Student_StudentIdOrderBySubjectRecord_SubjectCodeAsc(Long semesterRecordId, Long studentId);

    default List<AcademicMarkEntry> findBySubjectRecordSemesterRecordSemesterRecordId(Long studentId, Long semesterRecordId) {
        if (semesterRecordId == null) return java.util.Collections.emptyList();
        if (studentId == null) {
            return findBySubjectRecord_SemesterRecord_SemesterRecordIdOrderBySubjectRecord_SubjectCodeAsc(semesterRecordId);
        } else {
            return findBySubjectRecord_SemesterRecord_SemesterRecordIdAndSubjectRecord_SemesterRecord_Student_StudentIdOrderBySubjectRecord_SubjectCodeAsc(semesterRecordId, studentId);
        }
    }

    void deleteBySubjectRecord_SemesterRecord_SemesterRecordId(Long semesterRecordId);

    void deleteBySubjectRecord_SemesterRecord_SemesterRecordIdAndSubjectRecord_SemesterRecord_Student_StudentId(Long semesterRecordId, Long studentId);

    default void deleteBySubjectRecordSemesterRecordSemesterRecordId(Long semesterRecordId) {
        deleteBySubjectRecord_SemesterRecord_SemesterRecordId(semesterRecordId);
    }

    default void deleteBySubjectRecordSemesterRecordSemesterRecordId(Long studentId, Long semesterRecordId) {
        if (semesterRecordId == null) return;
        if (studentId == null) {
            deleteBySubjectRecord_SemesterRecord_SemesterRecordId(semesterRecordId);
        } else {
            deleteBySubjectRecord_SemesterRecord_SemesterRecordIdAndSubjectRecord_SemesterRecord_Student_StudentId(semesterRecordId, studentId);
        }
    }
}
