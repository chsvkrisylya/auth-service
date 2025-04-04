package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.actuator.controller.ActuatorController;
import habittracker.authservice.actuator.dto.ServiceInfoResponse;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.lang.reflect.Field;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * тест может падать с ошибкой:
 * MainInfoServiceImpIntegrationTest > initializationError FAILED
 * java.lang.IllegalStateException at DockerClientProviderStrategy.java:277
 */

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
class ActuatorControllerIntegrationTest {

    static {
        // Устанавливаем TCP-подключение к Docker
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375");
        System.setProperty("testcontainers.docker.client.strategy",
                "org.testcontainers.dockerclient.EnvironmentAndSystemPropertyClientProviderStrategy");
        System.setProperty("org.slf4j.simpleLogger.defaultLogLevel", "debug"); // Включаем подробные логи

        // Инициализация DockerClient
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

    private ActuatorController controller;

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @BeforeEach
    public void setUp() {
        controller = new ActuatorController();
    }

    @Test
    void getServiceInfoTest() {
        try {
            Field actuatorUrlField = ActuatorController.class.getDeclaredField("actuatorUrl");
            actuatorUrlField.setAccessible(true);
            actuatorUrlField.set(controller, "http://example.com/service-info");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to set actuatorUrl", e);
        }

        try {
            Field restTemplateField = ActuatorController.class.getDeclaredField("restTemplate");
            restTemplateField.setAccessible(true);
            RestTemplate mockRestTemplate = mock(RestTemplate.class);
            when(mockRestTemplate.getForEntity(anyString(), eq(ServiceInfoResponse.class))).thenReturn(
                    new ResponseEntity<>(new ServiceInfoResponse(), HttpStatus.OK));
            restTemplateField.set(controller, mockRestTemplate);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to set restTemplate", e);
        }

        ServiceInfoResponse result = controller.getServiceInfo();

        assertThat(result).isNotNull();
        assertThat(new ResponseEntity<>(new ServiceInfoResponse(), HttpStatus.OK).getStatusCode())
                .isEqualTo(HttpStatus.OK);
    }

    @Test
    void getServiceInfoWithMissingUrlTest() {
        controller = new ActuatorController();

        try {
            controller.getServiceInfo();

            fail("Expected IllegalArgumentException");

        } catch (IllegalArgumentException e) {

            assertThat(e).hasMessageContaining("URI is not absolute");
        }
    }
}
