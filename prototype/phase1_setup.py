import psycopg2
import random
from db_config import DB_PARAMS

def setup_database():
    """
    Phase 1: Setup Schema and Sample Data
    This maps to 'Phase 1: Query Collection & Analysis' in the Review-0 document,
    but provides the foundation for it.
    """
    try:
        conn = psycopg2.connect(**DB_PARAMS)
        cur = conn.cursor()
        
        print("--- Phase 1: Database Setup ---")
        
        # 1. Create Schema
        print("Creating tables...")
        with open('schema.sql', 'r') as f:
            cur.execute(f.read())
        
        # 2. Insert Sample Users (50,000)
        print("Inserting 50,000 users (this might take a few seconds)...")
        users = []
        for i in range(50000):
            users.append((f'user_{i}', f'email_{i}@example.com', random.randint(18, 80)))
        
        cur.executemany(
            "INSERT INTO users (username, email, age) VALUES (%s, %s, %s)",
            users
        )
        
        # 3. Insert Sample Orders (500,000)
        print("Inserting 500,000 orders...")
        orders = []
        for i in range(500000):
            orders.append((
                random.randint(1, 50000), # random user_id matching user count
                round(random.uniform(10.0, 1000.0), 2),
                random.choice(['pending', 'completed', 'shipped', 'cancelled'])
            ))
        
        cur.executemany(
            "INSERT INTO orders (user_id, total_amount, status) VALUES (%s, %s, %s)",
            orders
        )
        
        conn.commit()
        print("Database setup complete.")
        
    except Exception as e:
        print(f"Error: {e}")
        print("\nNOTE: Ensure PostgreSQL is running and your credentials in db_config.py are correct.")
    finally:
        if 'conn' in locals():
            cur.close()
            conn.close()

if __name__ == "__main__":
    setup_database()
