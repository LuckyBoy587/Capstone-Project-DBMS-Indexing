# Placement Readiness Index (PRI) — AI Agent Implementation Spec

## Overview

This document is a complete implementation guide for an AI agent to compute the
**Placement Readiness Index (PRI)** for a college student using only their LeetCode
public data. The final score is out of **100**.

> **API Endpoint:** `POST https://leetcode.com/graphql`
> **Headers:** `{ "Content-Type": "application/json" }`
> **No authentication required** (public data only)

---

## Score Components

| Component | Variable | Max Score | Primary Data Source |
|---|---|---|---|
| Problem Solving Score | PSS | 40 | `acSubmissionNum` |
| Difficulty Balance Score | DBS | 15 | `acSubmissionNum` |
| Consistency Score | CSS | 25 | `submissionCalendar`, `streak` |
| Submission Efficiency Score | SES | 10 | `totalSubmissionNum` |
| Volume Score | VS | 10 | `acSubmissionNum` |

**Final Formula:**

```
PRI = PSS + DBS + CSS + SES + VS
```

---

## Step 1 — Required GraphQL Queries

Make the following **3 POST requests** to `https://leetcode.com/graphql`.
All take `username` as a variable.

---

### Query 1: Submission Stats (`userSessionProgress`)

Fetches accepted and total submission counts per difficulty level.

```graphql
query userSessionProgress($username: String!) {
  allQuestionsCount {
    difficulty
    count
  }
  matchedUser(username: $username) {
    submitStats {
      acSubmissionNum {
        difficulty
        count
        submissions
      }
      totalSubmissionNum {
        difficulty
        count
        submissions
      }
    }
  }
}
```

**Variables:** `{ "username": "<target_username>" }`

**Fields to extract:**

| Field Path | Variable | Description |
|---|---|---|
| `acSubmissionNum[difficulty=Easy].count` | `E` | Easy problems accepted |
| `acSubmissionNum[difficulty=Medium].count` | `M` | Medium problems accepted |
| `acSubmissionNum[difficulty=Hard].count` | `H` | Hard problems accepted |
| `acSubmissionNum[difficulty=All].submissions` | `total_accepted_sub` | Total accepted submissions |
| `totalSubmissionNum[difficulty=All].submissions` | `total_sub` | Total submissions (all outcomes) |

---

### Query 2: User Calendar (`userProfileCalendar`)

Fetches daily submission activity for computing consistency metrics.

```graphql
query userProfileCalendar($username: String!, $year: Int) {
  matchedUser(username: $username) {
    userCalendar(year: $year) {
      activeYears
      streak
      totalActiveDays
      submissionCalendar
    }
  }
}
```

**Variables:** `{ "username": "<target_username>", "year": <current_year> }`

> Tip: Call this **twice** — once for the current year and once for the previous year —
> and merge the `submissionCalendar` JSON objects to get a full 365-day window.

**Fields to extract:**

| Field Path | Variable | Description |
|---|---|---|
| `userCalendar.streak` | `S_current` | Current active streak (days) |
| `userCalendar.totalActiveDays` | `D_total` | All-time total active days |
| `userCalendar.submissionCalendar` | `cal_json` | JSON string: `{ "unix_timestamp": count }` |

**Derive from `cal_json`:**

```python
import json, time

cal = json.loads(cal_json)  # e.g. { "1700000000": 3, "1700086400": 5, ... }

now             = int(time.time())
one_year_ago    = now - 365 * 86400
thirty_days_ago = now - 30  * 86400

D_365 = sum(1 for ts in cal if int(ts) >= one_year_ago)
D_30  = sum(1 for ts in cal if int(ts) >= thirty_days_ago)

# Longest streak
sorted_days = sorted(set(int(ts) // 86400 for ts in cal))
S_max, current = 1, 1
for i in range(1, len(sorted_days)):
    if sorted_days[i] - sorted_days[i-1] == 1:
        current += 1
        S_max = max(S_max, current)
    else:
        current = 1
```

---

### Query 3: Contest Ranking (`userContestRankingInfo`) *(Bonus — optional)*

```graphql
query userContestRankingInfo($username: String!) {
  userContestRanking(username: $username) {
    attendedContestsCount
    rating
    globalRanking
    totalParticipants
    topPercentage
    badge {
      name
    }
  }
  userContestRankingHistory(username: $username) {
    attended
    trendDirection
    problemsSolved
    totalProblems
    finishTimeInSeconds
    rating
    ranking
    contest {
      title
      startTime
    }
  }
}
```

**Variables:** `{ "username": "<target_username>" }`

| Field | Variable | Use |
|---|---|---|
| `userContestRanking.rating` | `contest_rating` | LeetCode ELO (~1500 avg) |
| `userContestRanking.attendedContestsCount` | `contests_attended` | Participation breadth |
| `userContestRanking.topPercentage` | `top_pct` | Global percentile |

---

## Step 2 — Score Calculation

---

### PSS — Problem Solving Score (max 40)

Weighted sum of problems solved. Hard = 7x, Medium = 3x, Easy = 1x.

```
W     = (E * 1) + (M * 3) + (H * 7)
W_max = 900   # benchmark: E=100, M=150, H=50 → 100 + 450 + 350
PSS   = min(W / W_max, 1.0) * 40
```

**Optional Log Scaling** (reduces diminishing returns for high grinders):

```python
import math
PSS_log = (math.log(1 + W) / math.log(1 + 900)) * 40
```

---

### DBS — Difficulty Balance Score (max 15)

Uses a **Difficulty Tilt Index (DTI)** — the weighted average difficulty per problem solved.
Easy gets tilt weight 1, Medium gets 4, Hard gets 9.
This ensures Easy problems contribute a small positive score rather than being zeroed out.

```
DTI     = (E * 1 + M * 4 + H * 9) / max(E + M + H, 1)
DTI_max = (100*1 + 150*4 + 50*9) / 300   # ≈ 3.833 (benchmark student)
DBS     = min(DTI / DTI_max, 1.0) * 15
```

**Intuition check:**

| Profile | E | M | H | DTI | DBS |
|---|---|---|---|---|---|
| Pure Easy grinder | 300 | 0 | 0 | 1.0 | ~3.9 |
| Average BTech | 100 | 80 | 20 | 3.0 | ~11.7 |
| Balanced (benchmark) | 100 | 150 | 50 | 3.83 | 15.0 |
| Hard-focused | 20 | 100 | 80 | 5.0 | 15.0 (capped) |

> Easy-only students get a small but non-zero score.
> Anyone with a healthy Medium + Hard mix reaches full marks.

---

### CSS — Consistency Score (max 25)

Three sub-scores derived from the submission calendar:

```
# a) Annual Activity (max 10) — target: 150 active days in last 365 days
CSS_1 = min(D_365 / 150, 1.0) * 10

# b) Longest Streak (max 8) — target: 30-day streak
CSS_2 = min(S_max / 30, 1.0) * 8

# c) Recency (max 7) — target: 15 active days in last 30 days
CSS_3 = min(D_30 / 15, 1.0) * 7

CSS = CSS_1 + CSS_2 + CSS_3
```

---

### SES — Submission Efficiency Score (max 10)

Measures code quality. Low acceptance rate = spamming until it passes.

```
acceptance_rate = total_accepted_sub / max(total_sub, 1)
SES             = min(acceptance_rate / 0.55, 1.0) * 10
```

> Target: 55% acceptance rate (above LeetCode's global average of ~45%).

---

### VS — Volume Score (max 10)

Raw problem count rewards breadth of exposure.

```
total = E + M + H
VS    = min(total / 300, 1.0) * 10
```

---

### Final PRI

```python
PRI = round(PSS + DBS + CSS + SES + VS, 2)
```

---

## Step 3 — Readiness Band Classification

```python
def classify(pri):
    if pri >= 85: return ("Ready",     "🏆", "Interview-ready candidate")
    if pri >= 70: return ("Strong",    "🟢", "Solid placement prospect")
    if pri >= 50: return ("Moderate",  "🟡", "Solving problems but inconsistent")
    if pri >= 30: return ("Developing","🟠", "Needs significant improvement")
    return             ("Beginner",   "🔴", "Just getting started")
```

| PRI Range | Tier | Interpretation |
|---|---|---|
| 85 – 100 | 🏆 Ready | Interview-ready |
| 70 – 85 | 🟢 Strong | Solid placement prospect |
| 50 – 70 | 🟡 Moderate | Active but gaps remain |
| 30 – 50 | 🟠 Developing | Needs consistent practice |
| 0 – 30 | 🔴 Beginner | Early stage |

---

## Step 4 — Full Python Implementation Reference

```python
import json, math, time

def classify(pri: float) -> tuple:
    if pri >= 85: return ("Ready",     "🏆", "Interview-ready candidate")
    if pri >= 70: return ("Strong",    "🟢", "Solid placement prospect")
    if pri >= 50: return ("Moderate",  "🟡", "Solving problems but inconsistent")
    if pri >= 30: return ("Developing","🟠", "Needs significant improvement")
    return             ("Beginner",   "🔴", "Just getting started")

def compute_pri(username: str, stats: dict, calendar: dict) -> dict:
    """
    Args:
        username: LeetCode username
        stats:    Response body from Query 1 (userSessionProgress)
        calendar: Merged response from Query 2 (both years combined)
    Returns:
        dict with all component scores and final PRI
    """

    # --- Extract submission stats ---
    ac      = stats["matchedUser"]["submitStats"]["acSubmissionNum"]
    total_s = stats["matchedUser"]["submitStats"]["totalSubmissionNum"]

    E = next((x["count"]       for x in ac      if x["difficulty"] == "Easy"),   0)
    M = next((x["count"]       for x in ac      if x["difficulty"] == "Medium"), 0)
    H = next((x["count"]       for x in ac      if x["difficulty"] == "Hard"),   0)
    total_accepted_sub = next((x["submissions"] for x in ac      if x["difficulty"] == "All"), 0)
    total_sub          = next((x["submissions"] for x in total_s if x["difficulty"] == "All"), 0)

    # --- Extract calendar data ---
    cal_raw = calendar["matchedUser"]["userCalendar"]["submissionCalendar"]
    cal     = json.loads(cal_raw)

    now             = int(time.time())
    one_year_ago    = now - 365 * 86400
    thirty_days_ago = now - 30  * 86400

    D_365 = sum(1 for ts in cal if int(ts) >= one_year_ago)
    D_30  = sum(1 for ts in cal if int(ts) >= thirty_days_ago)

    sorted_days = sorted(set(int(ts) // 86400 for ts in cal))
    S_max, current = (1, 1) if sorted_days else (0, 0)
    for i in range(1, len(sorted_days)):
        if sorted_days[i] - sorted_days[i-1] == 1:
            current += 1
            S_max = max(S_max, current)
        else:
            current = 1

    # --- PSS ---
    W   = E * 1 + M * 3 + H * 7
    PSS = min(W / 900, 1.0) * 40

    # --- DBS (Difficulty Tilt Index) ---
    total   = E + M + H
    DTI     = (E * 1 + M * 4 + H * 9) / max(total, 1)
    DTI_max = (100 * 1 + 150 * 4 + 50 * 9) / 300  # ≈ 3.833
    DBS     = min(DTI / DTI_max, 1.0) * 15

    # --- CSS ---
    CSS_1 = min(D_365 / 150, 1.0) * 10
    CSS_2 = min(S_max / 30,  1.0) * 8
    CSS_3 = min(D_30  / 15,  1.0) * 7
    CSS   = CSS_1 + CSS_2 + CSS_3

    # --- SES ---
    acceptance_rate = total_accepted_sub / max(total_sub, 1)
    SES = min(acceptance_rate / 0.55, 1.0) * 10

    # --- VS ---
    VS = min(total / 300, 1.0) * 10

    # --- Final PRI ---
    PRI = round(PSS + DBS + CSS + SES + VS, 2)

    return {
        "username": username,
        "inputs":   {
            "E": E, "M": M, "H": H,
            "D_365": D_365, "D_30": D_30,
            "S_max": S_max,
            "acceptance_rate": round(acceptance_rate, 3)
        },
        "scores": {
            "PSS": round(PSS, 2),
            "DBS": round(DBS, 2),
            "CSS": round(CSS, 2),
            "SES": round(SES, 2),
            "VS":  round(VS,  2)
        },
        "PRI":  PRI,
        "band": classify(PRI)
    }
```

---

## Step 5 — Error Handling Notes

| Scenario | Handling |
|---|---|
| User doesn't exist | `matchedUser` returns `null` — return `{ "PRI": null, "error": "User not found" }` |
| No calendar data | `submissionCalendar` is `"{}"` — all CSS sub-scores = 0 |
| No submissions at all | All stats = 0 — PRI = 0, band = Beginner |
| Private profile | Some fields return null — treat as 0, flag in response |
| Rate limiting | LeetCode may throttle — add 300ms delay between per-user requests in batch |

---

## Benchmark Reference

| Profile Type | E | M | H | D_365 | S_max | acc_rate | Expected PRI |
|---|---|---|---|---|---|---|---|
| Beginner | 10 | 2 | 0 | 10 | 3 | 35% | ~12 |
| Average BTech | 100 | 80 | 20 | 100 | 15 | 40% | ~55 |
| Strong Candidate | 120 | 150 | 40 | 140 | 28 | 50% | ~78 |
| Placement Ready | 100 | 150 | 50 | 160 | 35 | 58% | ~95 |

---

## Changelog

| Version | Change |
|---|---|
| v1.0 | Initial formula with PSS, DBS, CSS, SES, VS |
| v1.1 | DBS updated from proportion-based to Difficulty Tilt Index (DTI) — Easy now contributes tilt weight 1 instead of 0 |

---

*Placement Readiness Index v1.1*
