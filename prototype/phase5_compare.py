import psycopg2
from db_config import DB_PARAMS
from phase2_analyze import analyze_query
from phase3_identify import identify_bottlenecks
from phase4_recommend import recommend_indexes

def run_comparison():
    """
    Phase 5: Impact Comparison
    Maps to 'Phase 4: Impact Simulation' and 'Phase 5: Dashboard' 
    (represented here as a console summary).
    """
    query = "SELECT * FROM users WHERE age = 30"
    
    print("=== STARTING FULL OPTIMIZATION CYCLE ===\n")
    
    # 1. Capture 'Before' stats
    print("STEP 1: Baseline Analysis")
    before_plan = analyze_query(query)
    if not before_plan: return
    
    before_time = before_plan[0]['Execution Time']
    before_cost = before_plan[0]['Plan']['Total Cost']
    
    # 2. Identify Bottlenecks
    print("\nSTEP 2: Identifying Bottlenecks")
    bottlenecks = identify_bottlenecks(before_plan)
    
    # 3. Get Recommendation
    print("\nSTEP 3: Getting Recommendations")
    recommendations = recommend_indexes(bottlenecks)
    
    if not recommendations:
        print("No improvements possible with current rules.")
        return
    else:
        print(f"Available recommendations: {len(recommendations)}")
        for rec in recommendations:
            print(f"- {rec['sql']}")

    # 4. Apply Recommendation
    print("\nSTEP 4: Applying Optimization")
    rec = recommendations[0]
    conn = psycopg2.connect(**DB_PARAMS)
    cur = conn.cursor()
    try:
        print(f"Executing: {rec['sql']}")
        cur.execute(rec['sql'])
        conn.commit()
        print("Index created successfully.")
        
        # 5. Capture 'After' stats
        print("\nSTEP 5: Post-Optimization Analysis")
        after_plan = analyze_query(query)
        after_time = after_plan[0]['Execution Time']
        after_cost = after_plan[0]['Plan']['Total Cost']
        after_type = after_plan[0]['Plan']['Node Type']
        
        # 6. Final Report
        print("\n" + "="*40)
        print("FINAL PERFORMANCE COMPARISON")
        print("="*40)
        print(f"Metric         | Before         | After")
        print(f"---------------|----------------|-------------")
        print(f"Scan Type      | Seq Scan       | {after_type}")
        print(f"Total Cost     | {f'{before_cost:.2f}':<14} | {after_cost:.2f}")
        print(f"Execution Time | {f'{before_time:.3f} ms':<14} | {after_time:.3f} ms")
        
        improvement = ((before_time - after_time) / before_time) * 100
        print(f"\nIMPROVEMENT: {improvement:.1f}% reduction in execution time.")
        print("="*40)

    except Exception as e:
        print(f"Error during optimization: {e}")
    finally:
        # Cleanup: Remove the experimental index so the script can be run again
        index_name = rec['sql'].split()[2]
        print(f"\nCleaning up index {index_name}...")
        cur.execute(f"DROP INDEX IF EXISTS {index_name};")
        conn.commit()
        cur.close()
        conn.close()

if __name__ == "__main__":
    run_comparison()
