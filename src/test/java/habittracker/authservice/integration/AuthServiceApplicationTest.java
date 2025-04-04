package habittracker.authservice.integration;


import habittracker.authservice.AuthServiceApplication;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * тест может падать с ошибкой:
 * AuthServiceApplicationTest > initializationError FAILED
 * java.lang.IllegalStateException at DockerClientProviderStrategy.java:277
 * */

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
class AuthServiceApplicationTest {

	static {
		System.setProperty("DOCKER_HOST", "tcp://localhost:2375"); // Устанавливаем TCP-подключение к Docker

		// Инициализация DockerClient без закрытия
		DockerClientFactory.instance().client();
	}

	@Container
	public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest")
			.withDatabaseName("testdb")
			.withUsername("postgres")
			.withPassword("password");
	@Container
	public static PostgreSQLContainer<?> metricsPostgresContainer = new PostgreSQLContainer<>("postgres:16")
			.withDatabaseName("metricsdb")
			.withUsername("metrics")
			.withPassword("metrics");

	static {
		DockerClientFactory.instance().client();
	}

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.auth-service-db.url", postgresContainer::getJdbcUrl);
		registry.add("spring.datasource.auth-service-db.username", postgresContainer::getUsername);
		registry.add("spring.datasource.auth-service-db.password", postgresContainer::getPassword);

		registry.add("spring.datasource.app-metrics-db.url", metricsPostgresContainer::getJdbcUrl);
		registry.add("spring.datasource.app-metrics-db.username", metricsPostgresContainer::getUsername);
		registry.add("spring.datasource.app-metrics-db.password", metricsPostgresContainer::getPassword);
	}

	@BeforeAll
	static void loadEnv() {
		String dotenvPath = new File(System.getProperty("user.dir")).getParent();

		Dotenv dotenv = Dotenv.configure()
				.directory(dotenvPath)
				.filename(".env.local")
				.load();

		dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
	}

	@Test
	void contextLoads() {	//Базовый Spring Boot тест для проверки загрузки контекста
	}

}
