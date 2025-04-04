package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.mainapp.config.JwtSecretProperties;
import habittracker.authservice.mainapp.service.JwtProvider;
import io.github.cdimascio.dotenv.Dotenv;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SpringBootTest(classes = AuthServiceApplication.class)
class JwtProviderIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES_CONTAINER =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("testdb")
                    .withUsername("postgres")
                    .withPassword("password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES_CONTAINER::getUsername);
        registry.add("spring.datasource.password", POSTGRES_CONTAINER::getPassword);
    }

    @Autowired
    private JwtProvider jwtProvider;

    private UserDetails testUser;

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();
        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    /**
     * Создаем тестового юзера для каждого теста
     */
    @BeforeEach
    void setUp() {
        testUser = new User(
                "testuser",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

    /**
     * Тест генерации Access Token
     */
    @Test
    void generateAccessTokenShouldReturnValidToken() {
        //Получаем токен доступа
        String token = jwtProvider.generateAccessToken(testUser);

        // Проверяем, что он не пустой и проходит валидацию
        assertThat(token).isNotBlank();
        assertThat(jwtProvider.validateAccessToken(token)).isTrue();
    }

    /**
     * Тест генерации Refresh Token
     */
    @Test
    void generateRefreshTokenShouldReturnValidToken() {
        // Получаем рефреш токен
        String token = jwtProvider.generateRefreshToken(testUser);

        // Проверяем, что он не пустой и проходит валидацию
        assertThat(token).isNotBlank();
        assertThat(jwtProvider.validateRefreshToken(token)).isTrue();
    }

    /**
     * Тест валидации неверного токена
     */
    @Test
    void validateAccessTokenShouldReturnFalseForInvalidToken() {
        // Создаем не валидный токен
        String invalidToken = "invalid.token.string";

        // Проверяем что токен не проходит валидацию
        assertThat(jwtProvider.validateAccessToken(invalidToken)).isFalse();
    }

    /**
     * Тест извлечения claims
     */
    @Test
    void getAccessClaimsShouldReturnCorrectUserClaims() {
        // Генерируем токен доступа
        String token = jwtProvider.generateAccessToken(testUser);

        // Получаем доступ
        Claims claims = jwtProvider.getAccessClaims(token);

        // проверяем имя пользователя в subject и
        // роли через безопасное извлечение с InstanceOfAssertFactories
        assertThat(claims.getSubject()).isEqualTo("testuser");
        assertThat(claims)
                .extracting("roles", as(InstanceOfAssertFactories.LIST))
                .containsExactly("ROLE_USER");
    }

    /**
     * Тест на предоставление невалидного токена для получения доступа
     */
    @Test
    void getAccessClaimsShouldThrowForInvalidToken() {
        // Создаем не валидный токен
        String invalidToken = "invalid.token.string";

        // проверяем что метод выбрасывает нужное исключение
        assertThatThrownBy(() -> jwtProvider.getAccessClaims(invalidToken))
                .isInstanceOf(JwtException.class);
    }

    /**
     * Тест ошибок для неверных секретов
     */
    @Test
    void constructorShouldThrowForInvalidSecrets() {
        // Создаём объект с невалидными свойствами
        JwtSecretProperties invalidProps = new JwtSecretProperties();
        invalidProps.setAccess(null);
        invalidProps.setRefresh("");

        // Проверяем, что конструктор выбрасывает исключение
        assertThatThrownBy(() -> new JwtProvider(invalidProps))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be null or empty");
    }
}