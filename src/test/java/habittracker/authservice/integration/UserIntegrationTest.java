package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.mainapp.entity.User;
import habittracker.authservice.mainapp.repository.UserRepository;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@Transactional
public class UserIntegrationTest {

    @Autowired
    UserRepository userRepository;

    @Autowired
    EntityManager entityManager;

    static {
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375");

        DockerClientFactory.instance().client();
    }

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("testdb")
            .withUsername("postgres")
            .withPassword("password");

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

    @Test
    void testSaveAndRetrieveUser() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("password")
                .build();

        userRepository.save(user);

        entityManager.flush();
        entityManager.clear();

        User retrievedUser = userRepository.findById(user.getId()).orElse(null);

        assertThat(retrievedUser).isNotNull();
        assertThat(retrievedUser.getUsername()).isEqualTo("testuser");
        assertThat(retrievedUser.getPassword()).isEqualTo("password");
    }

    @Test
    void testUserDetailsMethods() {
        User user = User.builder()
                .id(1L)
                .username("testuser")
                .password("password")
                .build();

        userRepository.save(user);

        assertThat(user.isAccountNonExpired()).isTrue();
        assertThat(user.isAccountNonLocked()).isTrue();
        assertThat(user.isCredentialsNonExpired()).isTrue();
        assertThat(user.isEnabled()).isTrue();
    }

    @Test
    void testUniqueUsernameConstraint() {
        User user1 = User.builder()
                .id(1L)
                .username("testuser")
                .password("password")
                .build();

        userRepository.save(user1);

        User user2 = User.builder()
                .username("testuser")
                .password("password")
                .build();

        assertThatThrownBy(() -> userRepository.save(user2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void testNotNullConstraints() {
        User user = User.builder()
                .password("password")
                .build();

        assertThatThrownBy(() -> userRepository.save(user))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
