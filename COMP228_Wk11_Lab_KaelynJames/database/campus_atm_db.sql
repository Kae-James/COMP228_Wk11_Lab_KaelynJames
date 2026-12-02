-- This script creates the Campus Bank ATM database 

-- Create the database (DROP first so this script can be run again to reset the balances)
DROP DATABASE IF EXISTS campus_atm_db;
CREATE DATABASE campus_atm_db;
USE campus_atm_db;

-- Create the accounts table (one row per bank account)
CREATE TABLE accounts (
	account_id INT PRIMARY KEY AUTO_INCREMENT,
	account_number VARCHAR(20) NOT NULL UNIQUE,
	customer_name VARCHAR(100) NOT NULL,
	pin_hash VARCHAR(255) NOT NULL,
	balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
	created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create the transactions table (one row for every deposit or withdrawal)
CREATE TABLE transactions (
	transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
	account_id INT NOT NULL,
	transaction_type VARCHAR(20) NOT NULL,
	amount DECIMAL(12,2) NOT NULL,
	balance_after DECIMAL(12,2) NOT NULL,
	transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	FOREIGN KEY (account_id) REFERENCES accounts(account_id)
);

-- Insert two fictional sample accounts
-- SHA2('1234', 256) stores a hash of the PIN 1234, not the PIN itself
-- Test logins: 1001234567 / PIN 1234 and 1009876543 / PIN 5678
INSERT INTO accounts (account_number, customer_name, pin_hash, balance) VALUES
	('1001234567', 'Alex Janes', SHA2('1234', 256), 500.00),
	('1009876543', 'Jordan Birbel', SHA2('5678', 256), 250.00);

-- Check the tables
SELECT account_id, account_number, customer_name, balance, created_at FROM accounts;
SELECT * FROM transactions ORDER BY transaction_time DESC, transaction_id DESC;
