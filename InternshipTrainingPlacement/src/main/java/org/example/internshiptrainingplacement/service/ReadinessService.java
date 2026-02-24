package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.internshiptrainingplacement.dto.ReadinessScoreResponse;
import org.example.internshiptrainingplacement.dto.RecruiterStudentResponse;
import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.example.internshiptrainingplacement.entity.ReadinessScore;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.DailyCodingProgressRepository;
import org.example.internshiptrainingplacement.repository.ReadinessScoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReadinessService {

    private static final String FORMULA_VERSION = "v1.0";

    private final AuthenticatedStudentService authenticatedStudentService;
    private final DailyCodingProgressRepository dailyCodingProgressRepository;
    private final ReadinessScoreRepository readinessScoreRepository;

    public ReadinessService(AuthenticatedStudentService authenticatedStudentService,
                            DailyCodingProgressRepository dailyCodingProgressRepository,
                            ReadinessScoreRepository readinessScoreRepository) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.dailyCodingProgressRepository = dailyCodingProgressRepository;
        this.readinessScoreRepository = readinessScoreRepository;
    }

    @Transactional
    public ReadinessScoreResponse computeMyReadiness() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();

        DailyCodingProgress latestProgress = dailyCodingProgressRepository
                .findTopByStudentStudentIdOrderByProgressDateDesc(student.getStudentId())
                .orElse(null);

        double easy = latestProgress != null ? safeInt(latestProgress.getEasySolvedTotal()) : 0;
        double medium = latestProgress != null ? safeInt(latestProgress.getMediumSolvedTotal()) : 0;
        double hard = latestProgress != null ? safeInt(latestProgress.getHardSolvedTotal()) : 0;
        double currentStreak = latestProgress != null ? safeInt(latestProgress.getCurrentStreak()) : 0;
        double cgpa = student.getCgpa() != null ? student.getCgpa().doubleValue() : 0;

        double dsaScore = Math.min(100.0, (easy + (medium * 3.0) + (hard * 5.0)) / 3.0);
        double consistencyScore = Math.min(100.0, (currentStreak / 30.0) * 100.0);
        double academicScore = Math.min(100.0, (cgpa / 10.0) * 100.0);
        double skillScore = 0.0;

        double totalScore = (dsaScore * 0.40)
                + (consistencyScore * 0.25)
                + (academicScore * 0.20)
                + (skillScore * 0.15);

        ReadinessScore readinessScore = new ReadinessScore();
        readinessScore.setStudent(student);
        readinessScore.setDsaScore(scale(dsaScore));
        readinessScore.setConsistencyScore(scale(consistencyScore));
        readinessScore.setAcademicScore(scale(academicScore));
        readinessScore.setSkillScore(scale(skillScore));
        readinessScore.setTotalScore(scale(totalScore));
        readinessScore.setScoreFormulaVersion(FORMULA_VERSION);

        ReadinessScore saved = readinessScoreRepository.save(readinessScore);
        if (saved.getComputedAt() == null) {
            saved.setComputedAt(LocalDateTime.now());
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReadinessScoreResponse getMyLatestReadiness() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();

        ReadinessScore latest = readinessScoreRepository
                .findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("No readiness score found for student"));

        return toResponse(latest);
    }

    @Transactional(readOnly = true)
    public List<RecruiterStudentResponse> getRecruiterViewStudents() {
        Map<Long, ReadinessScore> latestByStudent = new LinkedHashMap<>();

        readinessScoreRepository.findAll().stream()
                .sorted(Comparator
                        .comparing(ReadinessScore::getComputedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(ReadinessScore::getScoreId, Comparator.nullsLast(Comparator.reverseOrder())))
                .forEach(score -> latestByStudent.putIfAbsent(score.getStudent().getStudentId(), score));

        return latestByStudent.values().stream()
                .map(score -> {
                    Student student = score.getStudent();
                    return new RecruiterStudentResponse(
                            student.getStudentId(),
                            student.getFullName(),
                            student.getEmail(),
                            student.getDepartment(),
                            student.getYearOfStudy(),
                            student.getGraduationYear(),
                            student.getCgpa(),
                            score.getTotalScore(),
                            score.getComputedAt()
                    );
                })
                .sorted(Comparator
                        .comparing(RecruiterStudentResponse::latestTotalScore, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(RecruiterStudentResponse::lastComputedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private ReadinessScoreResponse toResponse(ReadinessScore score) {
        return new ReadinessScoreResponse(
                score.getScoreId(),
                score.getTotalScore(),
                score.getDsaScore(),
                score.getConsistencyScore(),
                score.getAcademicScore(),
                score.getSkillScore(),
                score.getScoreFormulaVersion(),
                score.getComputedAt()
        );
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private BigDecimal scale(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
