def identify_bottlenecks(plan):
    """
    Phase 3: Bottleneck Identification
    Maps to 'Phase 2: Bottleneck Identification' in the Review-0 document.
    Identifies operations that indicate missing indexes or inefficient joins.
    """
    bottlenecks = []
    
    def walk_plan(node):
        node_type = node.get('Node Type')
        
        # Rule 1: Sequential Scans on large tables (approximated here as any Seq Scan)
        if node_type == 'Seq Scan':
            bottlenecks.append({
                "type": "Sequential Scan",
                "table": node.get('Relation Name'),
                "reason": "Scanning every row in the table. Inefficient for large datasets.",
                "filter": node.get('Filter')
            })
            
        # Rule 2: Nested Loops with high actual row counts
        if node_type == 'Nested Loop' and node.get('Actual Rows', 0) > 1000:
            bottlenecks.append({
                "type": "Heavy Nested Loop",
                "reason": "Joining many rows using a nested loop. May need better join indexes.",
                "actual_rows": node.get('Actual Rows')
            })
            
        # Recursively check sub-plans (Plans list)
        if 'Plans' in node:
            for subplan in node['Plans']:
                walk_plan(subplan)
    
    walk_plan(plan[0]['Plan'])
    
    print("--- Phase 3: Bottleneck Identification ---")
    if not bottlenecks:
        print("No significant bottlenecks found.")
    else:
        for b in bottlenecks:
            print(f"!!! FOUND: {b['type']} on {b.get('table', 'Join Node')}")
            print(f"    Reason: {b['reason']}")
            if b.get('filter'):
                print(f"    Filter involved: {b['filter']}")
            print()
            
    return bottlenecks

if __name__ == "__main__":
    # For testing, we simulate a plan structure
    mock_plan = [{
        "Plan": {
            "Node Type": "Seq Scan",
            "Relation Name": "users",
            "Filter": "(age = 25)",
            "Actual Rows": 150
        }
    }]
    identify_bottlenecks(mock_plan)
