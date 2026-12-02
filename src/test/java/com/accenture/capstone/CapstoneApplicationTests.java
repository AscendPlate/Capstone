package com.accenture.capstone;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CapstoneApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void rejectFutureDatesOfBirth() {
		InsuranceTestChecks.rejectFutureDatesOfBirth();
	}

	@Test
	void rejectIncorrectLoginPasswords() {
		InsuranceTestChecks.rejectIncorrectLoginPasswords();
	}

	@Test
	void rejectDuplicatePolicyRegistration() {
		InsuranceTestChecks.rejectDuplicatePolicyRegistration();
	}

}
