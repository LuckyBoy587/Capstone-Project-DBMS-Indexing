package org.example.internshiptrainingplacement.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.example.internshiptrainingplacement.entity.AcademicSemesterRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcademicSemesterRecordRepository extends JpaRepository<AcademicSemesterRecord, Long> {

    Optional<AcademicSemesterRecord> findByStudentStudentIdAndSemesterNoAndAcademicYear(Long studentId,
                                                                                         Integer semesterNo,
                                                                                         Integer academicYear);

    List<AcademicSemesterRecord> findByStudentStudentIdOrderByAcademicYearDescSemesterNoDesc(Long studentId);

    List<AcademicSemesterRecord> findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(Long studentId,
                                                                                                          Collection<String> statuses);

    Optional<AcademicSemesterRecord> findByStudentStudentIdAndSemesterNoAndAcademicYearAndStatusIn(Long studentId,
                                                                                                    Integer semesterNo,
                                                                                                    Integer academicYear,
                                                                                                    Collection<String> statuses);

    Optional<AcademicSemesterRecord> findTopByStudentStudentIdAndSemesterNoAndStatusInOrderByAcademicYearDescSemesterRecordIdDesc(Long studentId,
                                                                                                                                    Integer semesterNo,
                                                                                                                                    Collection<String> statuses);
}
