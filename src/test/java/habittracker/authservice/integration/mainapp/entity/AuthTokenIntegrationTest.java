package habittracker.authservice.integration.mainapp.entity;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.mainapp.entity.AuthToken;
import habittracker.authservice.mainapp.entity.User;
import habittracker.authservice.mainapp.repository.AuthTokenRepository;
import habittracker.authservice.mainapp.repository.UserRepository;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class AuthTokenIntegrationTest {

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("auth-service-db")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgresContainer::getUsername);
        registry.add("spring.datasource.password", postgresContainer::getPassword);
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

    @Autowired
    private AuthTokenRepository authTokenRepository;

    private AuthToken authToken;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Очистка всех таблиц
        authTokenRepository.deleteAll();
        userRepository.deleteAll();

        // Создание и сохранение User
        testUser = userRepository.save(
                User.builder()
                        .username("test_user")
                        .password("password")
                        .build()
        );

        // Создание AuthToken
        authToken = AuthToken.builder()
                .token("test-token-123")
                .user(testUser)
                .expirationDate(LocalDateTime.now().plusHours(1))
                .build();
    }

    /**
     * Проверка, что токен успешно сохраняется в базе данных
     */
    @Test
    void shouldSaveAuthTokenSuccessfully() {
        AuthToken savedToken = authTokenRepository.save(authToken);
        assertThat(savedToken.getId()).isNotNull();
        assertThat(savedToken.getToken()).isEqualTo("test-token-123");
        assertThat(savedToken.getUser().getId()).isEqualTo(testUser.getId());
    }

    /**
     * Проверка, что дата истечения токена устанавливается в будущее время при сохранении
     */
    @Test
    void shouldSetExpirationDateToFutureWhenSavingAuthToken() {
        AuthToken savedToken = authTokenRepository.save(authToken);
        assertThat(savedToken.getExpirationDate()).isAfter(LocalDateTime.now());
    }

    /**
     * Проверка, что сохранение токена без указания пользователя вызывает
     * исключение `DataIntegrityViolationException`
     */

    @Test
    void shouldFailWhenUserIsNull() {
        AuthToken token = AuthToken.builder()
                .token("valid-token")
                .user(null) // Обязательное поле
                .expirationDate(LocalDateTime.now().plusHours(1))
                .build();

        assertThatThrownBy(() -> authTokenRepository.save(token))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

}