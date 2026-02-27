package org.example.internshiptrainingplacement.service;

import java.util.List;
import org.example.internshiptrainingplacement.entity.LeetCodeAccount;
import org.example.internshiptrainingplacement.entity.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SyncSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(SyncSchedulerService.class);

    private final ProgressService progressService;

    public SyncSchedulerService(ProgressService progressService) {
        this.progressService = progressService;
    }

    @Scheduled(cron = "${app.sync.nightly-cron:0 0 2 * * *}")
    public void runNightlySync() {
        log.info("=== NIGHTLY SYNC STARTED ===");
        
        List<LeetCodeAccount> verifiedAccounts = progressService.getVerifiedAccountsForScheduledSync();
        log.info("Found {} verified LeetCode accounts to sync", verifiedAccounts.size());
        
        int success = 0;
        int failed = 0;
        int skipped = 0;

        for (LeetCodeAccount account : verifiedAccounts) {
            Student student = account.getStudent();
            if (student == null || student.getStudentId() == null) {
                log.warn("Skipping account with null/invalid student reference. accountId={}", account.getAccountId());
                skipped++;
                continue;
            }

            log.debug("Processing sync for studentId={}, username={}", student.getStudentId(), account.getLeetcodeUsername());
            try {
                progressService.syncForStudent(student, true);
                success++;
                log.debug("Sync completed successfully for studentId={}, username={}", 
                        student.getStudentId(), account.getLeetcodeUsername());
            } catch (Exception ex) {
                failed++;
                progressService.markSyncFailure(student.getStudentId(), ex.getMessage());
                log.error("Nightly sync failed for username='{}' (studentId={}): {}",
                        account.getLeetcodeUsername(), student.getStudentId(), ex.getMessage(), ex);
            }
        }

        log.info("=== NIGHTLY SYNC COMPLETED: success={}, failure={}, skipped={} ===", success, failed, skipped);
    }
}
