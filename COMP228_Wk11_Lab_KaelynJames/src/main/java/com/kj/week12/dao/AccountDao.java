// This program holds SQL for finding accounts
// Every value is set with PreparedStatement (? placeholders), which prevents SQL injection
// try-with-resources closes Connection (c), PreparedStatement (p) and ResultSet (r) automatically
package com.kj.week12.dao;

import com.kj.week12.model.Account;
import com.kj.week12.service.PinHasher;
import java.sql.*;

// Create AccountDao class
public class AccountDao {

	// Login (find account with this number and this PIN hash)
	// PinHasher turns typed PIN into hash, so only hashes are compared
	// Returns Account, or null if number or PIN is wrong
	public Account findByCredentials(String number, String pin) throws SQLException {
		String sql = "SELECT account_id,account_number,customer_name,balance FROM accounts WHERE account_number=? AND pin_hash=?";
		try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
			p.setString(1, number);
			p.setString(2, PinHasher.sha256(pin));
			try (ResultSet r = p.executeQuery()) {
				if (r.next())
					return new Account(r.getInt("account_id"), r.getString("account_number"),
							r.getString("customer_name"), r.getBigDecimal("balance"));
			}
		}
		return null;
	}

	// Read account by id (used to get latest balance)
	// Returns null if account does not exist
	public Account findById(int id) throws SQLException {
		String sql = "SELECT account_id,account_number,customer_name,balance FROM accounts "
				+ "WHERE account_id=?";
		try (Connection c = DatabaseConnection.getConnection();
				PreparedStatement p = c.prepareStatement(sql))
		{
			p.setInt(1, id);
			try (ResultSet r = p.executeQuery()) {
				if (r.next())
					return new Account(r.getInt("account_id"), r.getString("account_number"),
							r.getString("customer_name"), r.getBigDecimal("balance"));
			}
		}
		return null;
	}
}
