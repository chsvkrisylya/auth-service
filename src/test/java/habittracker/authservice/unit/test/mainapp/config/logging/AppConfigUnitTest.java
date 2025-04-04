package habittracker.authservice.unit.test.mainapp.config.logging;

import com.zaxxer.hikari.HikariDataSource;
import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.mainapp.config.logging.AppConfig;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * тест может падать с ошибкой:
 * AppConfigTest > initializationError FAILED
 * java.lang.IllegalStateException at DockerClientProviderStrategy.java:277
 */

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
@Disabled // пока выключены
class AppConfigUnitTest {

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

    @Mock
    private DataSourceProperties mockDataSourceProperties; // Мокируем DataSourceProperties

    @Autowired
//    @InjectMocks
    private AppConfig appConfig; // Используем @InjectMocks для реальной конфигурации

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        when(mockDataSourceProperties.getUrl()).thenReturn("jdbc:postgresql://localhost:5432/auth-service");
        when(mockDataSourceProperties.getUsername()).thenReturn("postgres");
        when(mockDataSourceProperties.getPassword()).thenReturn("postgres");

    }

    @Test
    void httpSessionEventPublisherShouldBeCreatedTest() {
        assertThat(appConfig.httpSessionEventPublisher()).isNotNull();
    }

    @Test
    void authServiceDataSourcePropertiesShouldBeCreatedWithCorrectConfigurationTest() {
        DataSourceProperties dataSourceProperties = appConfig.authServiceDataSourceProperties();
        // Используем реальный бин
        assertThat(dataSourceProperties).isNotNull();
        assertThat(dataSourceProperties.getUrl()).isEqualTo(postgresContainer.getJdbcUrl());
        assertThat(dataSourceProperties.getUsername()).isEqualTo("postgres");
        assertThat(dataSourceProperties.getPassword()).isEqualTo("password");
    }

    @Test
    void authServiceDataSourceShouldBeCreatedAndInitializedTest() {
        DataSource dataSource = appConfig.authServiceDataSource(); // Используем реальный бин
        assertThat(dataSource)
                .isNotNull()
                .withFailMessage("Expected instance of HikariDataSource")
                .isInstanceOf(HikariDataSource.class); // Проверка типа
    }

    @Test
    void authServiceTransactionManagerShouldBeCreatedWithCorrectEntityManagerFactoryTest() {

        var mockEntityManagerFactory = mock(EntityManagerFactory.class);

        PlatformTransactionManager transactionManager =
                appConfig.authServiceTransactionManager(mockEntityManagerFactory);
        assertThat(transactionManager).isNotNull();
    }
}
