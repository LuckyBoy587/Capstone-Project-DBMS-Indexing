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
   Run `python phase1_setup.py`. This creates the schema and inserts 60k rows.

4. **Step 2: Run Optimization Cycle**
   Run `python phase5_compare.py`. 
   
   This script will:
   - Run a query without an index.
   - Analyze the "Sequential Scan" bottleneck.
   - Recommend a specific index.
   - Apply the index.
   - Re-run the query and show you the % improvement.

## Key Concepts Learnt
- **Cost**: A unitless value used by PostgreSQL to estimate how much "work" a query takes.
- **Sequential Scan**: Reading the whole table from disk (Slow for large data).
- **Index Scan**: Using a B-tree to find rows directly (Fast).
- **Explain Analyze**: The source of truth for understanding database performance.
