package org.example.internshiptrainingplacement.repository;

import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.AcademicSubjectRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicSubjectRecordRepository extends JpaRepository<AcademicSubjectRecord, Long> {

    List<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(Long semesterRecordId);

    Optional<AcademicSubjectRecord> findBySemesterRecordSemesterRecordIdAndSubjectCodeIgnoreCase(Long semesterRecordId,
                                                                                                  String subjectCode);

    void deleteBySemesterRecordSemesterRecordId(Long semesterRecordId);
}
