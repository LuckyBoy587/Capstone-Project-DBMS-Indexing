package org.example.internshiptrainingplacement.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.example.internshiptrainingplacement.dto.LeetCodeStatusResponse;
import org.example.internshiptrainingplacement.dto.ProgressSyncResponse;
import org.example.internshiptrainingplacement.dto.StudentProgressResponse;
import org.example.internshiptrainingplacement.dto.LeetCodeAccountRequest;
import org.example.internshiptrainingplacement.entity.DailyCodingProgress;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.example.internshiptrainingplacement.entity.Student;
import org.example.internshiptrainingplacement.entity.StudentGithubAuth;
import org.example.internshiptrainingplacement.exception.BadRequestException;
import org.example.internshiptrainingplacement.exception.ConflictException;
import org.example.internshiptrainingplacement.exception.ResourceNotFoundException;
import org.example.internshiptrainingplacement.exception.TooManyRequestsException;
import org.example.internshiptrainingplacement.repository.DailyCodingProgressRepository;
import org.example.internshiptrainingplacement.repository.LeetCodeAccountRepository;
import org.example.internshiptrainingplacement.repository.StudentGithubAuthRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgressService {

    private static final Logger log = LoggerFactory.getLogger(ProgressService.class);
    private static final DateTimeFormatter NEXT_SYNC_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Value("${app.sync.disable-rate-limit:false}")
    private boolean disableRateLimit;

    private final AuthenticatedStudentService authenticatedStudentService;
    private final LeetCodeAccountRepository leetCodeAccountRepository;
    private final DailyCodingProgressRepository dailyCodingProgressRepository;
    private final StudentGithubAuthRepository studentGithubAuthRepository;
    private final ReadinessService readinessService;
    private final LeetCodeApiService leetCodeApiService;
    private final Map<Long, String> lastSyncStatusByStudent = new ConcurrentHashMap<>();

    public ProgressService(AuthenticatedStudentService authenticatedStudentService,
                           LeetCodeAccountRepository leetCodeAccountRepository,
                           DailyCodingProgressRepository dailyCodingProgressRepository,
                           StudentGithubAuthRepository studentGithubAuthRepository,
                           ReadinessService readinessService,
                           LeetCodeApiService leetCodeApiService) {
        this.authenticatedStudentService = authenticatedStudentService;
        this.leetCodeAccountRepository = leetCodeAccountRepository;
        this.dailyCodingProgressRepository = dailyCodingProgressRepository;
        this.studentGithubAuthRepository = studentGithubAuthRepository;
        this.readinessService = readinessService;
        this.leetCodeApiService = leetCodeApiService;
    }

    @Transactional
    public ProgressSyncResponse syncTodayProgress() {
        log.debug("Manual sync triggered for authenticated student");
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        log.debug("Student ID: {}", student.getStudentId());
        return syncForStudent(student, false);
    }

    @Transactional
    public LeetCodeStatusResponse linkLeetCodeAccount(LeetCodeAccountRequest request) {
        log.info("Linking LeetCode account for authenticated student: {}", request.username());
        Student student = authenticatedStudentService.getAuthenticatedStudent();

        // 1. Check if username is already taken by another student
        leetCodeAccountRepository.findByLeetcodeUsername(request.username())
                .ifPresent(existing -> {
                    if (!existing.getStudent().getStudentId().equals(student.getStudentId())) {
                        throw new ConflictException("LeetCode username is already linked to another account");
                    }
                });

        // 2. Ownership Verification via GitHub URL
        String leetCodeGithubUrl = leetCodeApiService.fetchLeetCodeGithubUrl(request.username());
        StudentGithubAuth githubAuth = studentGithubAuthRepository.findById(student.getStudentId())
                .orElseThrow(() -> new BadRequestException("You must have a linked GitHub account to verify LeetCode ownership."));

        String studentGithubUrl = "https://github.com/" + githubAuth.getGithubUsername();

        if (leetCodeGithubUrl == null || !leetCodeGithubUrl.equalsIgnoreCase(studentGithubUrl)) {
            log.warn("LeetCode ownership verification failed for student {}. Expected GitHub: {}, Found: {}",
                    student.getStudentId(), studentGithubUrl, leetCodeGithubUrl);
            throw new BadRequestException("LeetCode verification failed: Please link your GitHub account (" + studentGithubUrl + ") in your LeetCode profile settings.");
        }

        // 3. Resolve or create account record
        LeetCodeAccount account = leetCodeAccountRepository.findByStudentStudentId(student.getStudentId())
                .orElseGet(() -> {
                    LeetCodeAccount newAccount = new LeetCodeAccount();
                    newAccount.setStudent(student);
                    newAccount.setIsVerified(false);
                    return newAccount;
                });

        // 4. Update username and verify
        account.setLeetcodeUsername(request.username());
        account.setIsVerified(true);
        leetCodeAccountRepository.save(account);

        // 5. Initial sync to fetch stats
        syncForStudent(student, true);

        return new LeetCodeStatusResponse(
                account.getLeetcodeUsername(),
                account.getIsVerified(),
                account.getLastSyncedAt(),
                "SUCCESS"
        );
    }

    @Transactional
    public ProgressSyncResponse syncForStudent(Student student, boolean automated) {
        log.info("Syncing progress for studentId={}, automated={}", student.getStudentId(), automated);
        
        LeetCodeAccount account = leetCodeAccountRepository.findByStudentStudentId(student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Coding platform account not found for student"));
        log.debug("Found LeetCodeAccount: accountId={}, username={}, isVerified={}", 
                account.getAccountId(), account.getLeetcodeUsername(), account.getIsVerified());

        if (!automated) {
            if (disableRateLimit) {
                log.warn("DEV FLAG: rate limit is disabled (app.sync.disable-rate-limit=true)");
            } else {
                log.debug("Enforcing manual rate limit for accountId={}", account.getAccountId());
                enforceManualRateLimit(account);
            }
        }

        LocalDate today = LocalDate.now();
        log.debug("Checking for existing progress record for today: {}", today);
        DailyCodingProgress todayProgress = dailyCodingProgressRepository
                .findByAccountAccountIdAndProgressDate(account.getAccountId(), today)
                .orElseGet(() -> createEmptyProgress(student, account, today));
        log.debug("Progress record resolved. progressId={}", todayProgress.getProgressId());

        // Fetch real stats from LeetCode
        log.info("Fetching stats from LeetCode for username={}", account.getLeetcodeUsername());
        LeetCodeApiService.LeetCodeStats stats = leetCodeApiService.fetchUserStats(account.getLeetcodeUsername());
        log.info("LeetCode stats fetched successfully: easy={}, medium={}, hard={}, streak={}, maxStreak={}, rating={}, accRate={}",
                stats.easySolvedTotal, stats.mediumSolvedTotal, stats.hardSolvedTotal, stats.currentStreak, stats.longestStreak, stats.contestRating,
                (double)stats.totalAcceptedSubmissions / Math.max(1, stats.totalSubmissions));

        // problemsSolvedToday comes directly from the submission calendar for today's UTC date
        int currentTotal = stats.easySolvedTotal + stats.mediumSolvedTotal + stats.hardSolvedTotal;
        int problemsSolvedToday = stats.todaySubmissions;
        log.debug("problemsSolvedToday from calendar: {}, currentTotal={}", problemsSolvedToday, currentTotal);

        log.debug("Setting progress fields");
        todayProgress.setEasySolvedTotal(stats.easySolvedTotal);
        todayProgress.setMediumSolvedTotal(stats.mediumSolvedTotal);
        todayProgress.setHardSolvedTotal(stats.hardSolvedTotal);
        todayProgress.setTotalAcceptedSubmissions(stats.totalAcceptedSubmissions);
        todayProgress.setTotalSubmissions(stats.totalSubmissions);
        todayProgress.setProblemsSolvedToday(problemsSolvedToday);
        todayProgress.setCurrentStreak(stats.currentStreak);
        todayProgress.setLongestStreak(stats.longestStreak);
        todayProgress.setActiveDays365(stats.activeDays365);
        todayProgress.setActiveDays30(stats.activeDays30);
        todayProgress.setTotalActiveDays(stats.totalActiveDays);
        todayProgress.setTotalDaysSpan(stats.totalDaysSpan);
        todayProgress.setAverageGap(stats.averageGap);
        todayProgress.setTotalProblemsSolved(stats.totalProblemsSolved);
        todayProgress.setEasyBeatsPercentage(stats.easyBeats);
        todayProgress.setMediumBeatsPercentage(stats.mediumBeats);
        todayProgress.setHardBeatsPercentage(stats.hardBeats);
        todayProgress.setContestRating(stats.contestRating);

        log.debug("Saving DailyCodingProgress record");
        DailyCodingProgress saved = dailyCodingProgressRepository.save(todayProgress);
        log.info("DailyCodingProgress saved: progressId={}", saved.getProgressId());

        log.debug("Updating LeetCodeAccount: totalSolvedCache={}, lastSyncedAt=now", currentTotal);
        account.setTotalSolvedCache(currentTotal);
        account.setLastSyncedAt(LocalDateTime.now());
        // Verification is a separate process (removed automatic setIsVerified(true))
        leetCodeAccountRepository.save(account);
        log.info("LeetCodeAccount updated: accountId={}", account.getAccountId());

        log.debug("Recalculating readiness score for studentId={}", student.getStudentId());
        readinessService.recalculateAfterSync(student);
        lastSyncStatusByStudent.put(student.getStudentId(), "SUCCESS");
        log.info("Progress sync completed successfully for studentId={}", student.getStudentId());

        return new ProgressSyncResponse(
                saved.getProgressDate(),
                saved.getProblemsSolvedToday(),
                saved.getEasySolvedTotal(),
                saved.getMediumSolvedTotal(),
                saved.getHardSolvedTotal(),
                saved.getCurrentStreak(),
                saved.getTotalActiveDays(),
                saved.getTotalDaysSpan(),
                saved.getAverageGap(),
                saved.getTotalProblemsSolved(),
                saved.getContestRating(),
                account.getLastSyncedAt()
        );
    }

    @Transactional(readOnly = true)
    public Page<StudentProgressResponse> getMyProgress(Pageable pageable) {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        return dailyCodingProgressRepository.findByStudentStudentIdOrderByProgressDateDesc(student.getStudentId(), pageable)
                .map(progress -> new StudentProgressResponse(
                        progress.getProgressDate(),
                        progress.getProblemsSolvedToday(),
                        progress.getEasySolvedTotal(),
                        progress.getMediumSolvedTotal(),
                        progress.getHardSolvedTotal(),
                        progress.getCurrentStreak(),
                        progress.getTotalActiveDays(),
                        progress.getTotalDaysSpan(),
                        progress.getAverageGap(),
                        progress.getTotalProblemsSolved(),
                        progress.getContestRating()
                ));
    }

    @Transactional(readOnly = true)
    public LeetCodeStatusResponse getMyLeetCodeStatus() {
        Student student = authenticatedStudentService.getAuthenticatedStudent();
        LeetCodeAccount account = leetCodeAccountRepository.findByStudentStudentId(student.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Coding platform account not found for student"));

        String syncStatus = lastSyncStatusByStudent.getOrDefault(
                student.getStudentId(),
                account.getLastSyncedAt() != null ? "SUCCESS" : "NEVER_SYNCED"
        );

        return new LeetCodeStatusResponse(
                account.getLeetcodeUsername(),
                account.getIsVerified(),
                account.getLastSyncedAt(),
                syncStatus
        );
    }

    @Transactional(readOnly = true)
    public List<LeetCodeAccount> getAccountsForScheduledSync() {
        return leetCodeAccountRepository.findAll();
    }

    public void markSyncFailure(Long studentId, String message) {
        lastSyncStatusByStudent.put(studentId, "FAILED: " + message);
    }

    private void enforceManualRateLimit(LeetCodeAccount account) {
        if (account.getLastSyncedAt() == null) {
            log.debug("No previous sync record found. Rate limit check skipped.");
            return;
        }

        LocalDateTime nextAllowed = account.getLastSyncedAt().plusHours(1);
        if (LocalDateTime.now().isBefore(nextAllowed)) {
            log.warn("Rate limit exceeded. Next sync allowed at: {}", nextAllowed);
            throw new TooManyRequestsException("Next sync available at: " + nextAllowed.format(NEXT_SYNC_FORMATTER));
        }
        log.debug("Rate limit check passed. Account can sync.");
    }

    private DailyCodingProgress createEmptyProgress(Student student, LeetCodeAccount account, LocalDate date) {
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

}
