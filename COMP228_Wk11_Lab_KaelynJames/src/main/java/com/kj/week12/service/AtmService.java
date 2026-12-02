// This program holds ATM rules (login, balance, history, deposits, withdrawals and amount validation)
// MainApp calls these methods from background threads, never on JavaFX Application Thread
// Each deposit or withdrawal runs as one database unit of work in process()
package com.kj.week12.service;

import com.kj.week12.dao.*;
import com.kj.week12.model.Account;
import com.kj.week12.model.BankTransaction;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

// Create AtmService class
public class AtmService {

	// Creating objects of AccountDao and TransactionDao classes
	private final AccountDao accounts = new AccountDao();
	private final TransactionDao transactions = new TransactionDao();

	// Login (returns Account, or null if number or PIN is wrong)
	public Account login(String number, String pin) throws SQLException {
		return accounts.findByCredentials(number, pin);
	}

	// Gets account again from database (used by Refresh Balance)
	public Account getAccount(int id) throws SQLException {
		Account a = accounts.findById(id);
		if (a == null)
			throw new SQLException("Account not found.");
		return a;
	}

	// Gets transaction history, newest first
	public List<BankTransaction> getRecentTransactions(int id) throws SQLException {
		return transactions.findRecentByAccountId(id);
	}

	// Deposit and withdraw check amount first, so invalid amount never changes database
	public Account deposit(int id, BigDecimal amount) throws SQLException {
		validate(amount);
		return process(id, amount, "DEPOSIT");
	}

	public Account withdraw(int id, BigDecimal amount) throws SQLException {
		validate(amount);
		return process(id, amount, "WITHDRAWAL");
	}

	// Deposit or withdrawal as one database unit of work (6 steps from lab instructions)
	// Returns updated account, and if anything fails everything is rolled back
	private Account process(int id, BigDecimal amount, String type) throws SQLException {
		// SQL for locking row, updating balance and adding history row
		String lockSql = "SELECT balance FROM accounts WHERE account_id=? FOR UPDATE";
		String updateSql = "UPDATE accounts SET balance=? WHERE account_id=?";
		String insertSql = "INSERT INTO transactions(account_id,transaction_type,amount,balance_after) VALUES(?,?,?,?)";

		try (Connection c = DatabaseConnection.getConnection()) {
			// Step 1 (disable auto-commit, so nothing is saved until commit())
			c.setAutoCommit(false);
			try {
				// Step 2 (lock and read account row with SELECT ... FOR UPDATE)
				// Second ATM that wants this same account now has to wait its turn
				BigDecimal current;
				try (PreparedStatement p = c.prepareStatement(lockSql)) {
					p.setInt(1, id);
					try (ResultSet r = p.executeQuery()) {
						// Step 3 (check account exists)
						if (!r.next())
							throw new IllegalStateException("Account not found.");
						current = r.getBigDecimal("balance");
					}
				}

				// Step 3 (for withdrawal, check there is enough money)
				if (type.equals("WITHDRAWAL") && amount.compareTo(current) > 0)
					throw new IllegalStateException("Insufficient funds. Balance is $" + current);

				// Pause 1.5 seconds while row is locked, so demo can show "Processing..."
				// and second ATM waiting (Thread.sleep only pauses this background thread)
				Thread.sleep(1500);

				// Work out new balance (ternary adds for deposit, subtracts for withdrawal)
				BigDecimal newBalance = type.equals("DEPOSIT") ? current.add(amount) : current.subtract(amount);

				// Step 4 (update balance)
				try (PreparedStatement p = c.prepareStatement(updateSql)) {
					p.setBigDecimal(1, newBalance);
					p.setInt(2, id);
					p.executeUpdate();
				}

				// Step 5 (insert history row, including resulting balance)
				try (PreparedStatement p = c.prepareStatement(insertSql)) {
					p.setInt(1, id);
					p.setString(2, type);
					p.setBigDecimal(3, amount);
					p.setBigDecimal(4, newBalance);
					p.executeUpdate();
				}

				// Step 6 (commit only if every step worked, which also unlocks row)
				c.commit();

			} catch (Exception e) {
				// Something failed, so roll back and balance and history stay same (this also unlocks row)
				c.rollback();

				// Database problem
				if (e instanceof SQLException)
					throw (SQLException) e;
				// Rule problem (e.g. insufficient funds)
				throw new IllegalStateException(e.getMessage());
			}
		}
		// Return account with its new balance
		return getAccount(id);
	}

	// Validation for amount
	// Must be greater than zero, have no more than 2 decimal places, and fit DECIMAL(12,2) column
	private void validate(BigDecimal amount) {
		if (amount == null || amount.signum() <= 0)
			throw new IllegalArgumentException("Amount must be greater than $0.00.");
		if (amount.scale() > 2)
			throw new IllegalArgumentException("Amount can have no more than 2 decimal places.");
		if (amount.compareTo(new BigDecimal("9999999999.99")) > 0)
			throw new IllegalArgumentException("Amount is too large.");
	}
}
