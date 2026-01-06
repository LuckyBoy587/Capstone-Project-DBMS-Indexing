import re

def recommend_indexes(bottlenecks):
    """
    Phase 4: Index Recommendation Engine (Rule-based)
    Maps to 'Phase 3: Index Recommendation Engine' in the Review-0 document.
    """
    recommendations = []
    
    print("--- Phase 4: Recommendation Engine ---")
    
    for b in bottlenecks:
        if b['type'] == "Sequential Scan":
            # Very simple logic: Extract column name from filter string like '(age = 25)'
            filter_str = b.get('filter')
            if filter_str:
                # Regex to find words that look like column names before an operator
                match = re.search(r'\(([\w_]+)\s*[<>=!]+', filter_str)
                if match:
                    col = match.group(1)
                    table = b['table']
                    index_name = f"idx_{table}_{col}"
                    sql = f"CREATE INDEX {index_name} ON {table}({col});"
                    
                    recommendations.append({
                        "table": table,
                        "column": col,
                        "sql": sql,
                        "type": "Single-Column Index"
                    })
                    print(f"RECOMMENDATION: {b['type']} detected on {table}.")
                    print(f"SUGGESTION: Create {recommendations[-1]['type']} on {col}")
                    print(f"SQL: {sql}\n")
        
        elif b['type'] == "Heavy Nested Loop":
            print(f"RECOMMENDATION: {b['type']} detected.")
            print("SUGGESTION: Ensure join columns have foreign key indexes.")
            # In a more advanced version, we'd parse the 'Join Filter' or 'Index Cond'
            
    return recommendations

if __name__ == "__main__":
    # Mock bottlenecks
    test_bn = [{
        "type": "Sequential Scan",
        "table": "users",
        "filter": "(age = 25)"
    }]
    recommend_indexes(test_bn)
