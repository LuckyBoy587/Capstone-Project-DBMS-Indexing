-- Database Schema for Query Optimization Prototype
-- Focused on Users and Orders to demonstrate Join performance and Indexing

-- Drop tables if they exist for a clean setup
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL,
    age INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE orders (
    order_id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(user_id),
    total_amount DECIMAL(10, 2),
    status VARCHAR(20),
    order_date DATE
);

-- Note: We intentionally avoid creating non-PK indexes here 
-- to observe Sequential Scans in later phases.
