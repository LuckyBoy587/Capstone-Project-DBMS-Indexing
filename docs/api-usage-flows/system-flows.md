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
    - **A. Fetch & Update Progress (`DailyCodingProgress`) via LeetCode API**
        - Calls `LeetCodeApiService.fetchUserStats(username)` which POSTs to `https://leetcode.com/graphql` with the required headers (`Content-Type`, `Referer`, `Origin`, `User-Agent`).
        - Retrieves real cumulative Easy / Medium / Hard totals from `acSubmissionNum`.
        - Computes `currentStreak` by walking backwards through `submissionCalendar` (Unix epoch → submission count map).
        - Reads `contestRating` from `userContestRanking.rating` (defaults to `0` for unrated users).
        - Derives `problemsSolvedToday` = yesterday's cumulative total subtracted from today's (defaults to `0` on first sync).
        - **STORED:** Upserts today's `DAILY_CODING_PROGRESS` record; updates `LEETCODE_ACCOUNT.lastSyncedAt`.
        - **ERROR HANDLING:** Each student is wrapped in `try/catch`. A failure logs `username` + error message and increments the `failed` counter without aborting the batch.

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

1. Real coding usage stats (fetched live from LeetCode).
2. Readiness scores.
3. Placement eligibility status.

---

## Flow 2: Testing the Nightly Sync (Developer / QA)

**Goal:**
Verify that `SyncSchedulerService.runNightlySync()` correctly fetches real LeetCode data and stores it for all verified accounts without one failure breaking the batch.

**Prerequisites:**

1. At least two students seeded in `STUDENT` and `LEETCODE_ACCOUNT` tables:
   - **Student A** — a valid, public LeetCode username (e.g., `alice_lc`), `is_verified = 1`.
   - **Student B** — an intentionally invalid username (e.g., `__invalid_user_xyz__`), `is_verified = 1` (used to test fault isolation).
2. Application is running with outbound access to `https://leetcode.com`.

**Option 1 — Trigger via temporary cron override (recommended for dev)**

In `application.properties`, temporarily set the cron to run 2 minutes from now:
```properties
app.sync.nightly-cron=0 <MM+2> <HH> * * *
```
Restart the app and wait. Check application logs for the summary line:
```
Nightly sync completed: success=X, failure=Y, skipped=Z
```
Revert the cron expression afterward.

**Option 2 — Call the scheduler method directly via a test**

```java
@SpringBootTest
class SyncSchedulerServiceTest {

    @Autowired
    SyncSchedulerService syncSchedulerService;

    @Test
    void nightlySync_shouldCompleteWithoutThrowingForBatch() {
        // Should not throw even if individual students fail
        assertDoesNotThrow(() -> syncSchedulerService.runNightlySync());
    }
}
```

**What to validate after the sync runs:**

| Check | How |
|---|---|
| Student A has a `DAILY_CODING_PROGRESS` row for today | `SELECT * FROM DAILY_CODING_PROGRESS WHERE student_id = <A_id> AND progress_date = CURDATE()` |
| Totals match LeetCode profile | Compare `easy_solved_total + medium_solved_total + hard_solved_total` against the profile page |
| `LEETCODE_ACCOUNT.last_synced_at` updated | `SELECT last_synced_at FROM LEETCODE_ACCOUNT WHERE student_id = <A_id>` — should be within the last few minutes |
| Student B's failure is logged, not thrown | Check logs for `Nightly sync failed for username='__invalid_user_xyz__'` |
| Student A's readiness score recalculated | `SELECT * FROM READINESS_SCORE WHERE student_id = <A_id> ORDER BY computed_at DESC LIMIT 1` — `computed_at` should be recent |
| Batch summary log line present | Look for `Nightly sync completed: success=1, failure=1, skipped=0` in logs |
