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
import org.example.internshiptrainingplacement.entity.StudentCollegeEmailAuth;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.DailyCodingProgressRepository;
import org.example.internshiptrainingplacement.repository.ReadinessScoreRepository;
import org.example.internshiptrainingplacement.repository.StudentCollegeEmailAuthRepository;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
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
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository;
    private final ReadinessFormulaConfig formulaConfig;

    public ReadinessService(AuthenticatedStudentService authenticatedStudentService,
                            DailyCodingProgressRepository dailyCodingProgressRepository,
                            ReadinessScoreRepository readinessScoreRepository,
                            StudentSkillRepository studentSkillRepository,
                            StudentGithubAuthRepository studentGithubAuthRepository,
                            StudentCollegeEmailAuthRepository studentCollegeEmailAuthRepository,
                            ReadinessFormulaConfig formulaConfig) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.dailyCodingProgressRepository = dailyCodingProgressRepository;
        this.readinessScoreRepository = readinessScoreRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.studentCollegeEmailAuthRepository = studentCollegeEmailAuthRepository;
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

        // --- PSS: Problem Solving Score (max weight.pss) ---
        double w = input.easySolved * 1.0 + input.mediumSolved * 3.0 + input.hardSolved * 7.0;
        double pss = Math.min(w / 2100.0, 1.0) * formulaConfig.getWeight().getPss();

        // --- DBS: Difficulty Balance Score (max weight.dbs) ---
        double totalSolved = input.easySolved + input.mediumSolved + input.hardSolved;
        double dti = (input.easySolved * 1.0 + input.mediumSolved * 4.0 + input.hardSolved * 9.0) / Math.max(totalSolved, 1.0);
        double dtiMax = (100 * 1.0 + 150 * 4.0 + 50 * 9.0) / 300.0;
        double dbs = Math.min(dti / dtiMax, 1.0) * formulaConfig.getWeight().getDbs();

        // --- CSS: Consistency Score (max weight.css) ---
        // Formula: weight * (D/T)^2 * (1 / (1 + G)) * log(1 + P)
        double cssWeight = formulaConfig.getWeight().getCss();
        double presence = (double) input.totalActiveDays / Math.max(input.totalDaysSpan, 1);
        double gapPunishment = 1.0 / (1.0 + input.averageGap);
        double volumeReward = Math.log(1.0 + input.totalProblemsSolved);
        double css = cssWeight * Math.pow(presence, 2) * gapPunishment * volumeReward;
        double cssMax = 25.0;
        double cssTotal = 100.0;
        css = css * cssMax / cssTotal; // Scale CSS to its max weight
        // --- SES: Global Standing Score (max weight.ses) ---
        // Replacing raw acceptance rate with weighted global beats percentage standing
        double weightedBeats = (input.easyBeats * 0.2 + input.mediumBeats * 0.3 + input.hardBeats * 0.5);
        double ses = (weightedBeats / 100.0) * formulaConfig.getWeight().getSes();

        // --- VS: Volume Score (max weight.vs) ---
        double vs = Math.min(totalSolved / 300.0, 1.0) * formulaConfig.getWeight().getVs();
        double dsaScore = getDSAScore(pss, dbs, vs, ses); // Calculate DSA score before total for accurate mapping
        // --- Final PRI ---
        double totalScore = dsaScore + css; // Academic and Skill scores are currently set to 0

        LocalDate today = LocalDate.now();
        ReadinessScore score = readinessScoreRepository
                .findTopByStudentStudentIdAndComputedAtBetweenOrderByComputedAtDescScoreIdDesc(
                        student.getStudentId(),
                        today.atStartOfDay(),
                        today.atTime(LocalTime.MAX)
                )
                .orElseGet(ReadinessScore::new);

        score.setStudent(student);
        score.setDsaScore(scale(dsaScore)); // Mapping PSS, DBS, VS, SES to DSA field
        score.setConsistencyScore(scale(css));
        score.setSkillScore(BigDecimal.ZERO);      // Skill score set to 0 for now
        score.setAcademicScore(BigDecimal.ZERO);  // Academic not in PRI spec
        score.setTotalScore(scale(totalScore));
        score.setScoreFormulaVersion("v1.3 (PRI)");

        return readinessScoreRepository.save(score);
    }

    public double getDSAScore(double pss, double dbs, double vs, double ses) {
        double totalScore = pss + dbs + vs + ses;
        double totalWeight = formulaConfig.getWeight().getPss() + formulaConfig.getWeight().getDbs() + 
                             formulaConfig.getWeight().getVs() + formulaConfig.getWeight().getSes();
        int maxDSAScore = 40;
        double convertedScore = totalScore * maxDSAScore / totalWeight; 
        return convertedScore > maxDSAScore ? maxDSAScore : convertedScore; // Cap at maxDSAScore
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
        dsaInputs.put("pss_formula", "E*1 + M*3 + H*7");
        dsaInputs.put("dti_tilt", scale((input.easySolved * 1.0 + input.mediumSolved * 4.0 + input.hardSolved * 9.0) / Math.max(input.easySolved + input.mediumSolved + input.hardSolved, 1)));
        dsaInputs.put("volume_total", input.easySolved + input.mediumSolved + input.hardSolved);
        dsaInputs.put("total_accepted", input.totalAcceptedSubmissions);
        dsaInputs.put("total_submissions", input.totalSubmissions);
        dsaInputs.put("acceptance_rate", scale((double) input.totalAcceptedSubmissions / Math.max(input.totalSubmissions, 1) * 100) + "%");
        dsaInputs.put("easy_beats", input.easyBeats + "%");
        dsaInputs.put("medium_beats", input.mediumBeats + "%");
        dsaInputs.put("hard_beats", input.hardBeats + "%");
        dsaInputs.put("ses_target", "Weighted average of global standing (Beats %)");

        Map<String, Object> consistencyInputs = new LinkedHashMap<>();
        consistencyInputs.put("total_active_days", input.totalActiveDays);
        consistencyInputs.put("total_days_span", input.totalDaysSpan);
        consistencyInputs.put("average_gap", scale(input.averageGap));
        consistencyInputs.put("total_problems_solved", input.totalProblemsSolved);
        consistencyInputs.put("presence_score", scale((double) input.totalActiveDays / Math.max(input.totalDaysSpan, 1)));
        consistencyInputs.put("gap_punishment", scale(1.0 / (1.0 + input.averageGap)));
        consistencyInputs.put("volume_reward", scale(Math.log(1.0 + input.totalProblemsSolved)));
        consistencyInputs.put("formula", "weight * (D/T)^2 * (1/(1+G)) * log(1+P)");

        Map<String, Object> academicInputs = new LinkedHashMap<>();
        academicInputs.put("note", "Academic score is not included in PRI v1.3");

        Map<String, Object> skillInputs = new LinkedHashMap<>();
        skillInputs.put("verified_skill_count", input.verifiedSkillCount);
        skillInputs.put("note", "Skill score is currently set to 0.00 per system update");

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

                    String collegeEmail = studentCollegeEmailAuthRepository.findById(student.getStudentId())
                            .map(StudentCollegeEmailAuth::getCollegeEmail)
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
        int totalAccepted = latestProgress != null ? safeInt(latestProgress.getTotalAcceptedSubmissions()) : 0;
        int totalSubmissions = latestProgress != null ? safeInt(latestProgress.getTotalSubmissions()) : 0;
        int streak = latestProgress != null ? safeInt(latestProgress.getCurrentStreak()) : 0;
        int maxStreak = latestProgress != null ? safeInt(latestProgress.getLongestStreak()) : 0;
        int activeDays365 = latestProgress != null ? safeInt(latestProgress.getActiveDays365()) : 0;
        int activeDays30 = latestProgress != null ? safeInt(latestProgress.getActiveDays30()) : 0;
        int totalActiveDays = latestProgress != null ? safeInt(latestProgress.getTotalActiveDays()) : 0;
        int totalDaysSpan = latestProgress != null ? safeInt(latestProgress.getTotalDaysSpan()) : 0;
        double averageGap = latestProgress != null ? safeDouble(latestProgress.getAverageGap()) : 0.0;
        int totalProblemsSolved = latestProgress != null ? safeInt(latestProgress.getTotalProblemsSolved()) : 0;
        double easyBeats = latestProgress != null ? safeDouble(latestProgress.getEasyBeatsPercentage()) : 0;
        double mediumBeats = latestProgress != null ? safeDouble(latestProgress.getMediumBeatsPercentage()) : 0;
        double hardBeats = latestProgress != null ? safeDouble(latestProgress.getHardBeatsPercentage()) : 0;
        double cgpa = student.getCgpa() != null ? student.getCgpa().doubleValue() : 0;

        long verifiedSkills = studentSkillRepository.countByStudentStudentIdAndIsVerifiedTrue(student.getStudentId());
        Map<String, Long> proficiencyBreakdown = studentSkillRepository.findByStudentStudentIdOrderByUpdatedAtDescSkillIdDesc(student.getStudentId())
                .stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        skill -> "level_" + skill.getProficiencyLevel(),
                        LinkedHashMap::new,
                        java.util.stream.Collectors.counting()
                ));

        return new CalculationInput(easy, medium, hard, totalAccepted, totalSubmissions,
                streak, maxStreak, activeDays365, activeDays30, 
                totalActiveDays, totalDaysSpan, averageGap, totalProblemsSolved,
                easyBeats, mediumBeats, hardBeats, cgpa, verifiedSkills, proficiencyBreakdown);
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

    private double safeDouble(Double value) {
        return value == null ? 0.0 : value;
    }

    private BigDecimal scale(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private ReadinessScore buildTransientScore(Student student, CalculationInput input) {
        double w = input.easySolved * 1.0 + input.mediumSolved * 3.0 + input.hardSolved * 7.0;
        double pss = Math.min(w / 2100.0, 1.0) * formulaConfig.getWeight().getPss();
        double totalSolved = input.easySolved + input.mediumSolved + input.hardSolved;
        double dti = (input.easySolved * 1.0 + input.mediumSolved * 4.0 + input.hardSolved * 9.0) / Math.max(totalSolved, 1.0);
        double dtiMax = (100 * 1.0 + 150 * 4.0 + 50 * 9.0) / 300.0;
        double dbs = Math.min(dti / dtiMax, 1.0) * formulaConfig.getWeight().getDbs();
        
        double cssWeight = formulaConfig.getWeight().getCss();
        double presence = (double) input.totalActiveDays / Math.max(input.totalDaysSpan, 1);
        double gapPunishment = 1.0 / (1.0 + input.averageGap);
        double volumeReward = Math.log(1.0 + input.totalProblemsSolved);
        double css = cssWeight * Math.pow(presence, 2) * gapPunishment * volumeReward;
        
        double weightedBeats = (input.easyBeats * 0.2 + input.mediumBeats * 0.3 + input.hardBeats * 0.5);
        double ses = (weightedBeats / 100.0) * formulaConfig.getWeight().getSes();
        
        double vs = Math.min(totalSolved / 300.0, 1.0) * formulaConfig.getWeight().getVs();
        double dsaScore = getDSAScore(pss, dbs, vs, ses);
        double totalScore = dsaScore + css;

        ReadinessScore score = new ReadinessScore();
        score.setStudent(student);
        score.setDsaScore(scale(dsaScore));
        score.setConsistencyScore(scale(css));
        score.setSkillScore(BigDecimal.ZERO);
        score.setAcademicScore(BigDecimal.ZERO);
        score.setTotalScore(scale(totalScore));
        score.setScoreFormulaVersion("v1.3 (PRI)");
        score.setComputedAt(LocalDateTime.now());
        return score;
    }

    private record CalculationInput(int easySolved,
                                    int mediumSolved,
                                    int hardSolved,
                                    int totalAcceptedSubmissions,
                                    int totalSubmissions,
                                    int currentStreak,
                                    int longestStreak,
                                    int activeDays365,
                                    int activeDays30,
                                    int totalActiveDays,
                                    int totalDaysSpan,
                                    double averageGap,
                                    int totalProblemsSolved,
                                    double easyBeats,
                                    double mediumBeats,
                                    double hardBeats,
                                    double cgpa,
                                    long verifiedSkillCount,
                                    Map<String, Long> proficiencyBreakdown) {
    }
}
