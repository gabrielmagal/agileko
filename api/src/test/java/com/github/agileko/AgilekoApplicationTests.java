package com.github.agileko;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AgilekoApplicationTests {
	@Test
	void mainTest() {
		AgilekoApplication.main(new String[]{});
	}
}
