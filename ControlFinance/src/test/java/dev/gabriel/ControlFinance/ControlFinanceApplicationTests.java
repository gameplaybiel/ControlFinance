package dev.gabriel.ControlFinance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@ImportAutoConfiguration(exclude = UserDetailsServiceAutoConfiguration.class)
class ControlFinanceApplicationTests {

	@Test
	void contextLoads() {
	}

}
