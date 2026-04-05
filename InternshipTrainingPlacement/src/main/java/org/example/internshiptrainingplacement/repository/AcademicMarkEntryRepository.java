package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.AcademicMarkEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicMarkEntryRepository extends JpaRepository<AcademicMarkEntry, Long> {

    Optional<AcademicMarkEntry> findBySubjectRecordSubjectRecordId(Long subjectRecordId);

    List<AcademicMarkEntry> findBySubjectRecordSemesterRecordSemesterRecordId(Long semesterRecordId);

    void deleteBySubjectRecordSemesterRecordSemesterRecordId(Long semesterRecordId);
}
