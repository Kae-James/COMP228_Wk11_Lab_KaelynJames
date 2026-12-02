// This program holds SQL for reading transaction history
// PreparedStatement sets every value, and try-with-resources closes everything automatically
package com.kj.week12.dao;

import com.kj.week12.model.BankTransaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Create TransactionDao class
public class TransactionDao {

	// Read every transaction for one account (newest first)
	// Loop turns each row into BankTransaction object
	public List<BankTransaction> findRecentByAccountId(int accountId) throws SQLException {
		String sql = "SELECT transaction_id,"
				+ "transaction_type,"
				+ "amount,balance_after,"
				+ "transaction_time "
				+ "FROM transactions "
				+ "WHERE account_id=? "
				+ "ORDER BY "
				+ "transaction_time DESC, "
				+ "transaction_id DESC LIMIT 50";
		
		// Creates dynamic list and can grow in size as needed
		List<BankTransaction> list = new ArrayList<>();
		try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
			p.setInt(1, accountId);
			try (ResultSet r = p.executeQuery()) {
				while (r.next()) list.add(new BankTransaction(
						r.getLong("transaction_id"),
						r.getString("transaction_type"),
						r.getBigDecimal("amount"), 
						r.getBigDecimal("balance_after"),
						r.getTimestamp("transaction_time").toLocalDateTime()));
			}
		}
		return list;
	}
}
