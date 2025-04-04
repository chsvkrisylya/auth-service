package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.entity.User;
import habittracker.authservice.mainapp.repository.UserRepository;
import habittracker.authservice.mainapp.service.JpaUserDetailsService;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.util.Collections;
import java.util.Set;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SpringBootTest(classes = AuthServiceApplication.class)
@Transactional
public class JpaUserDetailsServiceIntegrationTest {

    static {
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375");
        DockerClientFactory.instance().client();
    }

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:16")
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

    @Autowired
    private JpaUserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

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
    void setUp() {
        // Очищаем таблицы в правильном порядке (сначала связующую, потом основные)
        entityManager.createNativeQuery("DELETE FROM user_roles").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM users").executeUpdate();
        entityManager.createNativeQuery("DELETE FROM roles").executeUpdate();

        // Сбрасываем sequence
        entityManager.createNativeQuery("ALTER SEQUENCE users_id_seq RESTART WITH 1").executeUpdate();
        entityManager.createNativeQuery("ALTER SEQUENCE roles_id_seq RESTART WITH 1").executeUpdate();

        // Создаем тестового пользователя без ролей
        User user = User.builder()
                .username("testuser")
                .password("password")
                .roles(Collections.emptySet())
                .build();
        userRepository.save(user);
    }

    /**
     * тест загрузка пользователя без ролей
     */
    @Test
    void loadUserByUsernameShouldReturnUserDetailsWhenUserExists() {
        // Вызов тестируемого метода для загрузки пользователя "testuser"
        UserDetails userDetails = userDetailsService.loadUserByUsername("testuser");
        // Проверяем, что объект не null, соответсвует имя пользователя и пароль
        // Список authorities должен быть пустым (пользователь без ролей)
        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername()).isEqualTo("testuser");
        assertThat(userDetails.getPassword()).isEqualTo("password");
        assertThat(userDetails.getAuthorities()).isEmpty();
    }

    /**
     * тест на проверку обработки отсутствующего пользователя
     */
    @Test
    void loadUserByUsernameShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist() {
        // Проверка, что вызов с несуществующим пользователем вызывает исключение
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("nonexistentuser"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    /**
     * тест  загрузка пользователя с ролями
     */
    @Test
    void loadUserByUsernameShouldContainAuthoritiesIfUserHasRoles() {
        // Создание нового пользователя
        User user = new User();
        user.setUsername("userwithroles");
        user.setPassword("password");

        // Создание ролей
        Role userRole = new Role("ROLE_USER");
        Role adminRole = new Role("ROLE_ADMIN");
        // Назначение ролей пользователю
        user.setRoles(Set.of(userRole, adminRole));
        // Сохранение пользователя
        userRepository.save(user);
        // Загрузка UserDetails
        UserDetails userDetails = userDetailsService.loadUserByUsername("userwithroles");
        // Проверка authorities: на null, размер,извлекаем и проверяем содержание
        assertThat(userDetails.getAuthorities())
                .isNotNull()
                .hasSize(2)
                .extracting("authority")
                .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }
}