package org.example.internshiptrainingplacement.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.internshiptrainingplacement.config.ReadinessFormulaConfig;
import org.example.internshiptrainingplacement.dto.ReadinessBreakdownResponse;
import org.example.internshiptrainingplacement.dto.ReadinessHistoryItemResponse;
import org.example.internshiptrainingplacement.dto.ReadinessScoreResponse;
import org.example.internshiptrainingplacement.dto.RecruiterStudentResponse;
import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.example.internshiptrainingplacement.entity.ReadinessScore;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.example.internshiptrainingplacement.entity.StudentLocalAuth;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.DailyCodingProgressRepository;
import org.example.internshiptrainingplacement.repository.ReadinessScoreRepository;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentLocalAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentSkillRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReadinessService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final DailyCodingProgressRepository dailyCodingProgressRepository;
    private final ReadinessScoreRepository readinessScoreRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final StudentLocalAuthRepository studentLocalAuthRepository;
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final ReadinessFormulaConfig formulaConfig;

    public ReadinessService(AuthenticatedStudentService authenticatedStudentService,
                            DailyCodingProgressRepository dailyCodingProgressRepository,
                            ReadinessScoreRepository readinessScoreRepository,
                            StudentSkillRepository studentSkillRepository,
                            StudentLocalAuthRepository studentLocalAuthRepository,
                            StudentGithubAuthRepository studentGithubAuthRepository,
                            ReadinessFormulaConfig formulaConfig) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.dailyCodingProgressRepository = dailyCodingProgressRepository;
        this.readinessScoreRepository = readinessScoreRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.studentLocalAuthRepository = studentLocalAuthRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.formulaConfig = formulaConfig;
    }

    @Transactional
    public ReadinessScoreResponse computeMyReadiness() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        return toResponse(recalculateForStudent(student));
    }

    @Transactional
    public ReadinessScoreResponse recalculateAfterSync(Student student) {
        return toResponse(recalculateForStudent(student));
    }

    @Transactional
    @CacheEvict(value = "recruiterStudents", allEntries = true)
    public ReadinessScore recalculateForStudent(Student student) {
        CalculationInput input = loadInput(student);

        double dsaScore = Math.min(100.0, (input.easySolved + (input.mediumSolved * 3.0) + (input.hardSolved * 5.0)) / 3.0);
        double consistencyScore = Math.min(100.0, (input.currentStreak / 30.0) * 100.0);
        double academicScore = Math.min(100.0, (input.cgpa / 10.0) * 100.0);
        double skillScore = Math.min(100.0, input.verifiedSkillCount * 10.0);

        double totalScore = (dsaScore * formulaConfig.getWeight().getDsa())
                + (consistencyScore * formulaConfig.getWeight().getConsistency())
                + (academicScore * formulaConfig.getWeight().getAcademic())
                + (skillScore * formulaConfig.getWeight().getSkill());

        LocalDate today = LocalDate.now();
        ReadinessScore score = readinessScoreRepository
                .findTopByStudentStudentIdAndComputedAtBetweenOrderByComputedAtDescScoreIdDesc(
                        student.getStudentId(),
                        today.atStartOfDay(),
                        today.atTime(LocalTime.MAX)
                )
                .orElseGet(ReadinessScore::new);

        score.setStudent(student);
        score.setDsaScore(scale(dsaScore));
        score.setConsistencyScore(scale(consistencyScore));
        score.setAcademicScore(scale(academicScore));
        score.setSkillScore(scale(skillScore));
        score.setTotalScore(scale(totalScore));
        score.setScoreFormulaVersion(formulaConfig.getFormula().getVersion());

        return readinessScoreRepository.save(score);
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
    public ReadinessBreakdownResponse getMyReadinessBreakdown() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        CalculationInput input = loadInput(student);

        ReadinessScore latest = readinessScoreRepository
                .findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(student.getStudentId())
                .orElseGet(() -> buildTransientScore(student, input));

        Map<String, Object> dsaInputs = new LinkedHashMap<>();
        dsaInputs.put("easy_count", input.easySolved);
        dsaInputs.put("medium_count", input.mediumSolved);
        dsaInputs.put("hard_count", input.hardSolved);
        dsaInputs.put("medium_weight", 3);
        dsaInputs.put("hard_weight", 5);

        Map<String, Object> consistencyInputs = new LinkedHashMap<>();
        consistencyInputs.put("current_streak", input.currentStreak);
        consistencyInputs.put("active_days_last_30", input.activeDaysLast30);

        Map<String, Object> academicInputs = new LinkedHashMap<>();
        academicInputs.put("raw_cgpa", scale(input.cgpa));
        academicInputs.put("cgpa_to_score_multiplier", 10);

        Map<String, Object> skillInputs = new LinkedHashMap<>();
        skillInputs.put("verified_skill_count", input.verifiedSkillCount);
        skillInputs.put("proficiency_breakdown", input.proficiencyBreakdown);

        return new ReadinessBreakdownResponse(
                latest.getDsaScore(),
                latest.getConsistencyScore(),
                latest.getAcademicScore(),
                latest.getSkillScore(),
                latest.getTotalScore(),
                latest.getScoreFormulaVersion(),
                latest.getComputedAt(),
                dsaInputs,
                consistencyInputs,
                academicInputs,
                skillInputs
        );
    }

    @Transactional(readOnly = true)
    public List<ReadinessHistoryItemResponse> getMyReadinessHistory(LocalDate from, LocalDate to) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();

        LocalDate effectiveTo = to != null ? to : LocalDate.now();
        LocalDate effectiveFrom = from != null ? from : effectiveTo.minusDays(29);

        LocalDateTime fromTs = effectiveFrom.atStartOfDay();
        LocalDateTime toTs = effectiveTo.atTime(LocalTime.MAX);

        return readinessScoreRepository
                .findByStudentStudentIdAndComputedAtBetweenOrderByComputedAtAscScoreIdAsc(student.getStudentId(), fromTs, toTs)
                .stream()
                .map(score -> new ReadinessHistoryItemResponse(
                        score.getComputedAt() != null ? score.getComputedAt().toLocalDate() : effectiveFrom,
                        score.getTotalScore(),
                        score.getDsaScore(),
                        score.getConsistencyScore(),
                        score.getAcademicScore(),
                        score.getSkillScore(),
                        score.getScoreFormulaVersion()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "recruiterStudents",
            key = "T(String).valueOf(#department)+'|'+T(String).valueOf(#minScore)+'|'+T(String).valueOf(#graduationYear)+'|'+T(String).valueOf(#minCgpa)+'|'+#pageable.pageNumber+'|'+#pageable.pageSize+'|'+#pageable.sort.toString()")
    public Page<RecruiterStudentResponse> getRecruiterViewStudents(String department,
                                                                   BigDecimal minScore,
                                                                   Integer graduationYear,
                                                                   BigDecimal minCgpa,
                                                                   Pageable pageable) {
        return readinessScoreRepository
                .findLatestScoresForRecruiter(department, minScore, graduationYear, minCgpa, pageable)
                .map(score -> {
                    Student student = score.getStudent();
                    String githubUsername = studentGithubAuthRepository.findById(student.getStudentId())
                            .map(StudentGithubAuth::getGithubUsername)
                            .orElse(null);

                    String personalEmail = studentGithubAuthRepository.findById(student.getStudentId())
                            .map(StudentGithubAuth::getEmail)
                            .orElse(null);

                    String collegeEmail = studentLocalAuthRepository.findById(student.getStudentId())
                            .map(StudentLocalAuth::getEmail)
                            .orElse(null);

                    return new RecruiterStudentResponse(
                            student.getStudentId(),
                            student.getFullName(),
                            collegeEmail,
                            personalEmail,
                            student.getDepartment(),
                            student.getYearOfStudy(),
                            student.getGraduationYear(),
                            student.getCgpa(),
                            student.getOnboardingStatus(),
                            githubUsername,
                            githubUsername != null ? "https://github.com/" + githubUsername : null,
                            score.getTotalScore(),
                            score.getComputedAt()
                    );
                });
    }

    @Transactional(readOnly = true)
    public BigDecimal getLatestTotalScoreForStudent(Long studentId) {
        return readinessScoreRepository.findTopByStudentStudentIdOrderByComputedAtDescScoreIdDesc(studentId)
                .map(ReadinessScore::getTotalScore)
                .orElse(BigDecimal.ZERO);
    }

    private CalculationInput loadInput(Student student) {
        DailyCodingProgress latestProgress = dailyCodingProgressRepository
                .findTopByStudentStudentIdOrderByProgressDateDesc(student.getStudentId())
                .orElse(null);

        int easy = latestProgress != null ? safeInt(latestProgress.getEasySolvedTotal()) : 0;
        int medium = latestProgress != null ? safeInt(latestProgress.getMediumSolvedTotal()) : 0;
        int hard = latestProgress != null ? safeInt(latestProgress.getHardSolvedTotal()) : 0;
        int streak = latestProgress != null ? safeInt(latestProgress.getCurrentStreak()) : 0;
        double cgpa = student.getCgpa() != null ? student.getCgpa().doubleValue() : 0;

        LocalDate today = LocalDate.now();
        int activeDays = (int) dailyCodingProgressRepository
                .countByStudentStudentIdAndProgressDateBetweenAndProblemsSolvedTodayGreaterThan(
                        student.getStudentId(),
                        today.minusDays(29),
                        today,
                        0
                );

        long verifiedSkills = studentSkillRepository.countByStudentStudentIdAndIsVerifiedTrue(student.getStudentId());
        Map<String, Long> proficiencyBreakdown = studentSkillRepository.findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(student.getStudentId())
                .stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        skill -> "level_" + skill.getProficiencyLevel(),
                        LinkedHashMap::new,
                        java.util.stream.Collectors.counting()
                ));

        return new CalculationInput(easy, medium, hard, streak, cgpa, activeDays, verifiedSkills, proficiencyBreakdown);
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

    private ReadinessScore buildTransientScore(Student student, CalculationInput input) {
        double dsaScore = Math.min(100.0, (input.easySolved + (input.mediumSolved * 3.0) + (input.hardSolved * 5.0)) / 3.0);
        double consistencyScore = Math.min(100.0, (input.currentStreak / 30.0) * 100.0);
        double academicScore = Math.min(100.0, (input.cgpa / 10.0) * 100.0);
        double skillScore = Math.min(100.0, input.verifiedSkillCount * 10.0);
        double totalScore = (dsaScore * formulaConfig.getWeight().getDsa())
                + (consistencyScore * formulaConfig.getWeight().getConsistency())
                + (academicScore * formulaConfig.getWeight().getAcademic())
                + (skillScore * formulaConfig.getWeight().getSkill());

        ReadinessScore score = new ReadinessScore();
        score.setStudent(student);
        score.setDsaScore(scale(dsaScore));
        score.setConsistencyScore(scale(consistencyScore));
        score.setAcademicScore(scale(academicScore));
        score.setSkillScore(scale(skillScore));
        score.setTotalScore(scale(totalScore));
        score.setScoreFormulaVersion(formulaConfig.getFormula().getVersion());
        score.setComputedAt(LocalDateTime.now());
        return score;
    }

    private record CalculationInput(int easySolved,
                                    int mediumSolved,
                                    int hardSolved,
                                    int currentStreak,
                                    double cgpa,
                                    int activeDaysLast30,
                                    long verifiedSkillCount,
                                    Map<String, Long> proficiencyBreakdown) {
    }
}
