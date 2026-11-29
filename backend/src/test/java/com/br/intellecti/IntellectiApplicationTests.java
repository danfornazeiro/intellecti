package com.br.intellecti;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Sobe o contexto completo (inclui Flyway). Só roda quando há um banco configurado,
 * ex.: DATABASE_URL=jdbc:postgresql://localhost:5432/intellecti.
 */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DATABASE_URL", matches = ".+")
class IntellectiApplicationTests {

	@Test
	void contextLoads() {
	}

}
