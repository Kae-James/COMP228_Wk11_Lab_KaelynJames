// This program holds one bank account after successful login
// PIN is never kept in this object (only database has PIN hash)
package com.kj.week12.model;

import java.math.BigDecimal;

// Create Account class
public class Account {

	// Fields (final means they cannot change after object is created)
	// BigDecimal is used for money, never double
	private final int accountId;
	private final String accountNumber, customerName;
	private final BigDecimal balance;

	// Constructor (sets all fields)
	public Account(int accountId, String accountNumber, String customerName, BigDecimal balance) {
		this.accountId = accountId;
		this.accountNumber = accountNumber;
		this.customerName = customerName;
		this.balance = balance;
	}

	// Getters
	public int getAccountId() { return accountId; }
	public String getAccountNumber() { return accountNumber; }
	public String getCustomerName() { return customerName; }
	public BigDecimal getBalance() { return balance; }

	// Masked account number hides all but last 4 digits (1001234567 becomes ******4567)
	public String getMaskedNumber() { return "******" + accountNumber.substring(accountNumber.length() - 4); }
}
