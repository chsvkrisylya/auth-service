package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.entity.User;
import habittracker.authservice.mainapp.repository.UserRepository;
import io.github.cdimascio.dotenv.Dotenv;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
public class RoleIntegrationTest {

    static {
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375"); // Устанавливаем TCP-подключение к Docker
        System.setProperty("testcontainers.docker.client.strategy",
                "org.testcontainers.dockerclient.EnvironmentAndSystemPropertyClientProviderStrategy");
        DockerClientFactory.instance().client();
    }

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("testdb")
            .withUsername("postgres")
            .withPassword("password");

    static {
        DockerClientFactory.instance().client();
    }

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
    UserRepository userRepository;

    @Autowired
    EntityManager entityManager;

    @Test
    @Transactional
    public void testRoleAsGrantedAuthority() {
        Role userRole = new Role(1L, "ROLE_USER");

        GrantedAuthority authority = userRole;

        assertThat(authority.getAuthority()).isEqualTo("ROLE_USER");
    }

    @Test
    @Transactional
    void testAssignRoleToUser() {
        Role role = new Role(1L, "ROLE_USER");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        User user = new User(1L, "testuser", "password", roles);

        assertThat(user.getRoles()).hasSize(1);
        assertThat(user.getRoles().iterator().next().getName()).isEqualTo("ROLE_USER");
    }

    @Test
    @Transactional
    public void testSaveAndRetrieveRoleThroughUser() {
        Role role = new Role(1L, "Role_USER");
        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = new User(1L, "testuser", "password", roles);

        userRepository.save(user);

        entityManager.flush();
        entityManager.clear();

        User retrievedUser = userRepository.findByUsername(user.getUsername()).orElse(null);

        assertThat(retrievedUser).isNotNull();
        assertThat(retrievedUser.getRoles()).hasSize(1);
        assertThat(retrievedUser.getRoles()).extracting(Role::getName).containsExactly("ROLE_USER");
    }

    @Test
    public void testNotNullConstraints() {
        Role role = new Role();
        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = new User(1L, "testuser", "password", roles);

        assertThatThrownBy(() -> userRepository.save(user))
                .isInstanceOf(Exception.class);
    }

    @Test
    public void testCascadeOperations() {
        Role role = new Role(1L, "ROLE_USER");
        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = new User(1L, "testuser", "password", roles);
        userRepository.save(user);

        userRepository.delete(user);

        assertThat(userRepository.findById(user.getId())).isEmpty();

        Role retrievedRole = entityManager.find(Role.class, role.getId());
        assertThat(retrievedRole).isNotNull();
    }
}