# System / Backend API Usage Flows

This document outlines automated background flows executed by the system itself.

---

## Flow 1: Nightly Progress Sync & Score Update

**User Intent:**
System automatically keeps student data fresh and recalculates readiness scores without user intervention.

**Trigger:**
Scheduled Cron Job (Defaults to 02:00 AM daily). `SyncSchedulerService.runNightlySync()`.

**Steps (Internal Call Chain):**

1. **ACTION:** `progressService.getVerifiedAccountsForScheduledSync()`
    **Purpose:** Retrieve all `LEETCODE_ACCOUNT` records marked as `isVerified = true`.
    **Data:**
    - **READ:** List of accounts.

2. **ACTION:** `progressService.syncForStudent(student, automated=true)`
    **Purpose:** Execute update logic for a specific student.

    **Sub-steps:**
    - **A. Fetch & Update Progress (`DailyCodingProgress`)**
        - Retrieves latest solved counts (Easy/Medium/Hard).
        - Computes current streak.
        - Updates contest rating.
        - **STORED:** Saves/Updates `Today's Progress` record.

    - **B. Recalculate Readiness (`ReadinessService.recalculateAfterSync`)**
        - **COMPUTED:** Reads the fresh progress data + academic data + skills.
        - Applies `ReadinessFormulaConfig` weights:
            - DSA (from LeetCode progress)
            - Consistency (Streak)
            - Academic (CGPA)
            - Skills (Verified count)
        - **STORED:** Inserts a new `READINESS_SCORE` record for today.

**End Result:**
By morning, all active students have up-to-date:

1. Coding usage stats.
2. Readiness scores.
3. Placement eligibility status.
