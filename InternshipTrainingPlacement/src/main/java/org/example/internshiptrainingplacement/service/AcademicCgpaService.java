package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.example.internshiptrainingplacement.dto.AcademicCgpaResponse;
import org.example.internshiptrainingplacement.entity.AcademicMarkEntry;
import org.example.internshiptrainingplacement.entity.AcademicRecordStatus;
import org.example.internshiptrainingplacement.entity.AcademicSemesterRecord;
import org.example.internshiptrainingplacement.entity.AcademicSubjectRecord;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.repository.AcademicMarkEntryRepository;
import org.example.internshiptrainingplacement.repository.AcademicSemesterRecordRepository;
import org.example.internshiptrainingplacement.repository.AcademicSubjectRecordRepository;
import org.example.internshiptrainingplacement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AcademicCgpaService {

    private static final Collection<String> INCLUDED_STATUSES =
            List.of(AcademicRecordStatus.PUBLISHED.getValue(), AcademicRecordStatus.LOCKED.getValue());
    private static final BigDecimal PASS_MARK = BigDecimal.valueOf(50);
    private static final BigDecimal CGPA_TO_ACADEMIC_MULTIPLIER = BigDecimal.valueOf(2);
    private static final BigDecimal ACADEMIC_SCORE_CAP = BigDecimal.valueOf(20);

    private final AcademicSemesterRecordRepository semesterRecordRepository;
    private final AcademicSubjectRecordRepository subjectRecordRepository;
    private final AcademicMarkEntryRepository markEntryRepository;
    private final StudentRepository studentRepository;

    public AcademicCgpaService(AcademicSemesterRecordRepository semesterRecordRepository,
                               AcademicSubjectRecordRepository subjectRecordRepository,
                               AcademicMarkEntryRepository markEntryRepository,
                               StudentRepository studentRepository) {
        this.semesterRecordRepository = semesterRecordRepository;
        this.subjectRecordRepository = subjectRecordRepository;
        this.markEntryRepository = markEntryRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public AcademicCgpaResponse calculateForStudent(Long studentId) {
        List<AcademicSemesterRecord> semesters = semesterRecordRepository
                .findByStudentStudentIdAndStatusInOrderByAcademicYearDescSemesterNoDesc(studentId, INCLUDED_STATUSES);

        if (semesters.isEmpty()) {
            return new AcademicCgpaResponse(
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    AcademicGradePolicy.policyName(),
                    "No published/locked semesters found"
            );
        }

        BigDecimal weightedGradePoints = BigDecimal.ZERO;
        int totalCreditsCounted = 0;
        int totalSubjectsConsidered = 0;
        int totalSubjectsPassed = 0;
        int totalSubjectsFailed = 0;
        int totalSubjectsAbsent = 0;
        int totalSubjectsIncomplete = 0;

        for (AcademicSemesterRecord semester : semesters) {
            List<AcademicSubjectRecord> subjects = subjectRecordRepository
                    .findBySemesterRecordSemesterRecordIdOrderBySubjectCodeAsc(semester.getSemesterRecordId());
            List<AcademicMarkEntry> entries = markEntryRepository
                    .findBySubjectRecordSemesterRecordSemesterRecordId(semester.getSemesterRecordId());

            Map<Long, AcademicMarkEntry> markBySubjectId = new HashMap<>();
            for (AcademicMarkEntry entry : entries) {
                markBySubjectId.put(entry.getSubjectRecord().getSubjectRecordId(), entry);
            }

            for (AcademicSubjectRecord subject : subjects) {
                int credits = subject.getCredits() != null ? subject.getCredits() : 0;
                if (credits <= 0) {
                    continue;
                }

                totalSubjectsConsidered++;
                AcademicMarkEntry entry = markBySubjectId.get(subject.getSubjectRecordId());

                if (entry == null || entry.getSubjectTotal() == null) {
                    totalSubjectsIncomplete++;
                    continue;
                }

                if (Boolean.TRUE.equals(entry.getAbsentCia1())
                        || Boolean.TRUE.equals(entry.getAbsentCia2())
                        || Boolean.TRUE.equals(entry.getAbsentPractical())
                        || Boolean.TRUE.equals(entry.getAbsentFinal())) {
                    totalSubjectsAbsent++;
                    continue;
                }

                BigDecimal total = entry.getSubjectTotal();
                if (total.compareTo(PASS_MARK) < 0) {
                    totalSubjectsFailed++;
                    continue;
                }

                BigDecimal gradePoint = AcademicGradePolicy.toGradePoint(total);
                weightedGradePoints = weightedGradePoints.add(gradePoint.multiply(BigDecimal.valueOf(credits)));
                totalCreditsCounted += credits;
                totalSubjectsPassed++;
            }
        }

        BigDecimal cgpa = totalCreditsCounted > 0
                ? weightedGradePoints.divide(BigDecimal.valueOf(totalCreditsCounted), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        BigDecimal penalty = BigDecimal.valueOf(totalSubjectsFailed).multiply(BigDecimal.valueOf(1.5));
        BigDecimal academicScore = cgpa.multiply(CGPA_TO_ACADEMIC_MULTIPLIER)
                .subtract(penalty)
                .max(BigDecimal.ZERO)
                .min(ACADEMIC_SCORE_CAP)
                .setScale(2, RoundingMode.HALF_UP);

        String note = buildCalculationNote(totalSubjectsPassed, totalSubjectsFailed, totalSubjectsAbsent, totalSubjectsIncomplete);

        return new AcademicCgpaResponse(
                cgpa,
                academicScore,
                totalSubjectsConsidered,
                totalSubjectsPassed,
                totalSubjectsFailed,
                totalSubjectsAbsent,
                totalSubjectsIncomplete,
                totalCreditsCounted,
                AcademicGradePolicy.policyName(),
                note
        );
    }

    @Transactional(readOnly = true)
    public BigDecimal resolveCgpaForStudent(Long studentId) {
        return calculateForStudent(studentId).cgpa();
    }

    @Transactional
    public BigDecimal refreshStudentCgpaSnapshot(Long studentId) {
        BigDecimal cgpa = resolveCgpaForStudent(studentId);
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student != null) {
            student.setCgpa(cgpa);
            studentRepository.save(student);
        }
        return cgpa;
    }

    private String buildCalculationNote(int passed, int failed, int absent, int incomplete) {
        return "Passed=" + passed
                + ", Failed=" + failed
                + ", Absent=" + absent
                + ", Incomplete=" + incomplete
                + " (failed/absent/incomplete excluded from CGPA denominator)";
    }
}