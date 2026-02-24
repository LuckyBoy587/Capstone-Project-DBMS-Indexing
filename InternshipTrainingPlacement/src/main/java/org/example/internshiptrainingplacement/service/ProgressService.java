package org.example.internshiptrainingplacement.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;
import org.example.internshiptrainingplacement.dto.ProgressSyncResponse;
import org.example.internshiptrainingplacement.entity.CodingPlatformAccount;
import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.repository.CodingPlatformAccountRepository;
import org.example.internshiptrainingplacement.repository.DailyCodingProgressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgressService {

    private final AuthenticatedStudentService authenticatedStudentService;
    private final CodingPlatformAccountRepository codingPlatformAccountRepository;
    private final DailyCodingProgressRepository dailyCodingProgressRepository;

    public ProgressService(AuthenticatedStudentService authenticatedStudentService,
                           CodingPlatformAccountRepository codingPlatformAccountRepository,
                           DailyCodingProgressRepository dailyCodingProgressRepository) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.codingPlatformAccountRepository = codingPlatformAccountRepository;
        this.dailyCodingProgressRepository = dailyCodingProgressRepository;
    }

    @Transactional
    public ProgressSyncResponse syncTodayProgress() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        CodingPlatformAccount account = codingPlatformAccountRepository.findByStudentStudentId(student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Coding platform account not found for student"));

        LocalDate today = LocalDate.now();
        DailyCodingProgress todayProgress = dailyCodingProgressRepository
                .findByAccountAccountIdAndProgressDate(account.getAccountId(), today)
                .orElseGet(() -> createEmptyProgress(student, account, today));

        DailyCodingProgress baseline = todayProgress.getProgressId() != null
                ? todayProgress
                : dailyCodingProgressRepository.findTopByStudentStudentIdOrderByProgressDateDesc(student.getStudentId())
                        .orElse(null);

        int easyDelta = randomBetween(0, 4);
        int mediumDelta = randomBetween(0, 3);
        int hardDelta = randomChance(0.60) ? randomBetween(0, 2) : 0;
        int solvedDelta = easyDelta + mediumDelta + hardDelta;

        int baseEasy = safeInt(baseline != null ? baseline.getEasySolvedTotal() : null);
        int baseMedium = safeInt(baseline != null ? baseline.getMediumSolvedTotal() : null);
        int baseHard = safeInt(baseline != null ? baseline.getHardSolvedTotal() : null);

        todayProgress.setEasySolvedTotal(baseEasy + easyDelta);
        todayProgress.setMediumSolvedTotal(baseMedium + mediumDelta);
        todayProgress.setHardSolvedTotal(baseHard + hardDelta);
        todayProgress.setProblemsSolvedToday(todayProgress.getProgressId() != null
                ? safeInt(todayProgress.getProblemsSolvedToday()) + solvedDelta
                : solvedDelta);

        todayProgress.setCurrentStreak(computeStreak(student.getStudentId(), today, todayProgress.getProblemsSolvedToday()));
        todayProgress.setContestRating(computeContestRating(baseline));

        DailyCodingProgress saved = dailyCodingProgressRepository.save(todayProgress);

        account.setTotalSolvedCache(saved.getEasySolvedTotal() + saved.getMediumSolvedTotal() + saved.getHardSolvedTotal());
        account.setLastSyncedAt(LocalDateTime.now());
        codingPlatformAccountRepository.save(account);

        return new ProgressSyncResponse(
                saved.getProgressDate(),
                saved.getProblemsSolvedToday(),
                saved.getEasySolvedTotal(),
                saved.getMediumSolvedTotal(),
                saved.getHardSolvedTotal(),
                saved.getCurrentStreak(),
                saved.getContestRating(),
                account.getLastSyncedAt()
        );
    }

    private DailyCodingProgress createEmptyProgress(Student student, CodingPlatformAccount account, LocalDate date) {
        DailyCodingProgress progress = new DailyCodingProgress();
        progress.setStudent(student);
        progress.setAccount(account);
        progress.setProgressDate(date);
        progress.setProblemsSolvedToday(0);
        progress.setEasySolvedTotal(0);
        progress.setMediumSolvedTotal(0);
        progress.setHardSolvedTotal(0);
        progress.setCurrentStreak(0);
        return progress;
    }

    private int computeStreak(Long studentId, LocalDate today, int solvedToday) {
        if (solvedToday <= 0) {
            return 0;
        }

        DailyCodingProgress yesterday = dailyCodingProgressRepository
                .findByStudentStudentIdAndProgressDate(studentId, today.minusDays(1))
                .orElse(null);

        if (yesterday == null || safeInt(yesterday.getProblemsSolvedToday()) <= 0) {
            return 1;
        }

        return safeInt(yesterday.getCurrentStreak()) + 1;
    }

    private Integer computeContestRating(DailyCodingProgress baseline) {
        if (baseline == null || baseline.getContestRating() == null) {
            if (randomChance(0.30)) {
                return null;
            }
            return randomBetween(1400, 1901);
        }

        int adjusted = baseline.getContestRating() + randomBetween(-15, 21);
        return Math.max(800, Math.min(3000, adjusted));
    }

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private int randomBetween(int minInclusive, int maxExclusive) {
        return ThreadLocalRandom.current().nextInt(minInclusive, maxExclusive);
    }

    private boolean randomChance(double threshold) {
        return ThreadLocalRandom.current().nextDouble() < threshold;
    }
}