// This program holds login details (account number and PIN) and checks them
package com.kj.week12.model;

// Create Login class
public class Login {

	// Fields (final means they cannot change after object is created)
	private final String acctNo;
	private final String pin;

	// Constructor with validation at model class
	// Throws IllegalArgumentException with friendly message if anything is wrong
	public Login(String acctNo, String pin) {
		// Both fields must be entered
		if (acctNo == null || pin == null || acctNo.trim().isEmpty() || pin.trim().isEmpty()) {
			throw new IllegalArgumentException("Please enter your account number and PIN.");
		}
		// Account number must be digits only, and PIN must be exactly 4 digits
		if (!acctNo.trim().matches("\\d{6,20}") || !pin.trim().matches("\\d{4}")) {
			throw new IllegalArgumentException("Account number must be digits only and PIN must be 4 digits.");
		}
		this.acctNo = acctNo.trim();
		this.pin = pin.trim();
	}

	// Getters
	public String getAcctNo() { return acctNo; }
	public String getPin() { return pin; }
}
