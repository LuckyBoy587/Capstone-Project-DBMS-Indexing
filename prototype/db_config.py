# Database configuration defaults
# Modify these values to match your local PostgreSQL setup

DB_PARAMS = {
    "dbname": "postgres",
    "user": "postgres",
    "password": "root",
    "host": "localhost",
    "port": "5432"
}

def get_connection_string():
    return f"dbname={DB_PARAMS['dbname']} user={DB_PARAMS['user']} password={DB_PARAMS['password']} host={DB_PARAMS['host']} port={DB_PARAMS['port']}"
