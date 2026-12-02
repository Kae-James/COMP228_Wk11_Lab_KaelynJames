// This program turns PIN into SHA-256 hash
package com.kj.week12.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

// Create PinHasher class
public final class PinHasher {

	/*
	 * Hashing turns plain text into scrambled text that cannot be turned back
	 * For example, PIN 1234 becomes 03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4
	 * Database stores only this hash, so real PIN is never saved
	 */

	// Private constructor
	private PinHasher() {
	}

	// Returns SHA-256 hash of PIN (256 bit wide)
	public static String sha256(String pin) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(md.digest(pin.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
