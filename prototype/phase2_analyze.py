import psycopg2
import json
from db_config import DB_PARAMS

def analyze_query(sql):
    """
    Phase 2: Query Analysis
    Maps to 'Phase 1.3: Execute EXPLAIN ANALYZE' in the Review-0 document.
    """
    try:
        conn = psycopg2.connect(**DB_PARAMS)
        cur = conn.cursor()
        
        print(f"--- Phase 2: Analyzing Query ---\nSQL: {sql}\n")
        
        # We use EXPLAIN (FORMAT JSON, ANALYZE) to get machine-readable output 
        # plus actual execution timing.
        explain_query = f"EXPLAIN (FORMAT JSON, ANALYZE) {sql}"
        cur.execute(explain_query)
        plan_data = cur.fetchone()[0]
        
        # The plan structure is a list of objects (usually one for the main query)
        main_plan = plan_data[0]['Plan']
        
        print("KEY EXECUTION METRICS:")
        print(f"- Node Type: {main_plan.get('Node Type')}")
        print(f"- Startup Cost: {main_plan.get('Startup Cost')}")
        print(f"- Total Cost: {main_plan.get('Total Cost')}")
        print(f"- Plan Rows: {main_plan.get('Plan Rows')} (estimated)")
        print(f"- Actual Rows: {main_plan.get('Actual Rows')} (actual)")
        print(f"- Actual Runtime: {plan_data[0]['Execution Time']} ms")
        
        return plan_data
        
    except Exception as e:
        print(f"Error: {e}")
        return None
    finally:
        if 'conn' in locals():
            cur.close()
            conn.close()

if __name__ == "__main__":
    # Example: A query that filters on age (no index currently exists)
    example_sql = "SELECT * FROM users WHERE age = 25"
    analyze_query(example_sql)
