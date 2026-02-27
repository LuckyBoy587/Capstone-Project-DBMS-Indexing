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
        List<LeetCodeAccount> verifiedAccounts = progressService.getVerifiedAccountsForScheduledSync();
        int success = 0;
        int failed = 0;
        int skipped = 0;

        for (LeetCodeAccount account : verifiedAccounts) {
            Student student = account.getStudent();
            if (student == null || student.getStudentId() == null) {
                skipped++;
                continue;
            }

            try {
                progressService.syncForStudent(student, true);
                success++;
            } catch (Exception ex) {
                failed++;
                progressService.markSyncFailure(student.getStudentId(), ex.getMessage());
                log.warn("Nightly sync failed for studentId={}: {}", student.getStudentId(), ex.getMessage());
            }
        }

        log.info("Nightly sync completed: success={}, failure={}, skipped={}", success, failed, skipped);
    }
}
