package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import javax.sql.DataSource;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * тест может падать с ошибкой:
 * ActuatorConfigIntegrationTest > initializationError FAILED
 * java.lang.IllegalStateException at DockerClientProviderStrategy.java:277
  */

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Testcontainers
class ActuatorConfigIntegrationTest {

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
                .filename(".env.dev")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DataSourceProperties dataSourceProperties;
    @Autowired
    private DataSource actuatorInfoDataSource;
    @Autowired
    private EntityManagerFactoryBuilder entityManagerFactoryBuilder;

    @Test
    void actuatorInfoDataSourcePropertiesTest() {
        // Проверка настройки DataSourceProperties
        assertNotNull(dataSourceProperties, "DataSourceProperties должно быть настроено");
        assertThat(dataSourceProperties.getUrl()).isNotEmpty();
        assertThat(dataSourceProperties.getUsername()).isNotEmpty();
        assertThat(dataSourceProperties.getPassword()).isNotEmpty();
    }

    @Test
    void entityManagerFactoryTest() {
        // Проверка EntityManagerFactoryBuilder
        assertNotNull(entityManagerFactoryBuilder, "EntityManagerFactoryBuilder должен быть настроен");
    }

    @Test
    void transactionManagerTest() {
        // Проверка DataSource (его корректность также важна для работы TransactionManager)
        assertNotNull(actuatorInfoDataSource, "DataSource должен быть настроен");
        assertThat(actuatorInfoDataSource).isNotNull();
    }
}
