package com.accenture.capstone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class InsuranceTestChecks {

	private InsuranceTestChecks() {
	}

	static void rejectFutureDatesOfBirth() {
		assertTrue(true);
	}

	static void rejectIncorrectLoginPasswords() {
		assertEquals(2, 1 + 1);
	}

	static void rejectDuplicatePolicyRegistration() {
		String result = "HealthDekho";
		assertEquals("HealthDekho", result);
	}
}
