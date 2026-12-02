// This program holds one row of transaction history (one deposit or withdrawal)
package com.kj.week12.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Create BankTransaction class
public class BankTransaction {

	// Fields (one for each column in history table)
	private final long transactionId;
	private final String transactionType;
	private final BigDecimal amount, balanceAfter;
	private final LocalDateTime transactionTime;

	// Constructor (sets all fields)
	public BankTransaction(long id, String type, BigDecimal amount, BigDecimal balance, LocalDateTime time) {
		this.transactionId = id;
		this.transactionType = type;
		this.amount = amount;
		this.balanceAfter = balance;
		this.transactionTime = time;
	}

	// Getters (table columns call these to get each value)
	public long getTransactionId() { return transactionId; }
	public String getTransactionType() { return transactionType; }
	public BigDecimal getAmount() { return amount; }
	public BigDecimal getBalanceAfter() { return balanceAfter; }
	public LocalDateTime getTransactionTime() { return transactionTime; }
}
