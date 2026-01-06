# Database Query Optimization Prototype

This prototype implements the core concepts of the "Database Query Optimization" research project. It focuses on the lifecycle of a query bottleneck being identified and resolved via indexing.

## Mapping to Review-0 Document

| Phase in Doc | Prototype Component | Logic Implemented |
|--------------|---------------------|-------------------|
| **Phase 1** | `phase2_analyze.py` | Uses `EXPLAIN ANALYZE` to capture plan metrics. |
| **Phase 2** | `phase3_identify.py`| Detects `Seq Scan` and `Heavy Nested Loops`. |
| **Phase 3** | `phase4_recommend.py`| Rule-based engine suggest index for filtered columns. |
| **Phase 4** | `phase5_compare.py` | Calculates cost/time reduction percentages. |
| **Phase 5** | Console Output | Summarizes performance gains (replacing Dashboard). |

## How to Run

1. **Install Dependencies:**
   ```bash
   pip install -r requirements.txt
   ```

2. **Configure Database:**
   Edit `db_config.py` with your PostgreSQL credentials.

3. **Step 1: Setup Data**
   Run `python phase1_setup.py`. This creates the schema and inserts 550,000 rows.

4. **Step 2: Run Optimization Cycle**
   Run `python phase5_compare.py`. 
   
   This script will:
   - Run a query without an index.
   - Analyze the "Sequential Scan" bottleneck.
   - Recommend a specific index.
   - Apply the index.
   - Re-run the query and show you the % improvement.

## Sample Output

```text
=== STARTING FULL OPTIMIZATION CYCLE ===

STEP 1: Baseline Analysis
--- Phase 2: Analyzing Query ---
SQL: SELECT * FROM users WHERE age = 30

KEY EXECUTION METRICS:
- Node Type: Seq Scan
- Startup Cost: 0.0
- Total Cost: 1140.0
- Plan Rows: 807 (estimated)
- Actual Rows: 800.0 (actual)
- Actual Runtime: 5.3 ms

STEP 2: Identifying Bottlenecks
--- Phase 3: Bottleneck Identification ---
!!! FOUND: Sequential Scan on users
    Reason: Scanning every row in the table. Inefficient for large datasets.
    Filter involved: (age = 30)

STEP 3: Getting Recommendations
--- Phase 4: Recommendation Engine ---
RECOMMENDATION: Sequential Scan detected on users.
SUGGESTION: Create Single-Column Index on age
SQL: CREATE INDEX idx_users_age ON users(age);

Available recommendations: 1
- CREATE INDEX idx_users_age ON users(age);

STEP 4: Applying Optimization
Executing: CREATE INDEX idx_users_age ON users(age);
Index created successfully.

STEP 5: Post-Optimization Analysis
--- Phase 2: Analyzing Query ---
SQL: SELECT * FROM users WHERE age = 30

KEY EXECUTION METRICS:
- Node Type: Bitmap Heap Scan
- Startup Cost: 10.54
- Total Cost: 558.06
- Plan Rows: 807 (estimated)
- Actual Rows: 800.0 (actual)
- Actual Runtime: 1.74 ms

========================================
FINAL PERFORMANCE COMPARISON
========================================
Metric         | Before         | After
---------------|----------------|-------------,
Scan Type      | Seq Scan       | Bitmap Heap Scan
Total Cost     | 1140.00        | 558.06
Execution Time | 5.300 ms       | 1.740 ms

IMPROVEMENT: 67.2% reduction in execution time.
========================================

Cleaning up index idx_users_age...
```

## Key Concepts Learnt
- **Cost**: A unitless value used by PostgreSQL to estimate how much "work" a query takes.
- **Sequential Scan**: Reading the whole table from disk (Slow for large data).
- **Index Scan**: Using a B-tree to find rows directly (Fast).
- **Explain Analyze**: The source of truth for understanding database performance.
