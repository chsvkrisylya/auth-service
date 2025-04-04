package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.mainapp.client.UserRestClient;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("local")
class UserRestControllerIntegrationTest {

    static {
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375"); // Устанавливаем TCP-подключение к Docker

        // Инициализация DockerClient без закрытия
        DockerClientFactory.instance().client();
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRestClient userRestClient;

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

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAssignRoleFromAdminPage() throws Exception {
        String email = "user@example.com";
        String roleName = "ROLE_USER";

        when(userRestClient.assignRoleToUserFromAdminPage(email, roleName)).thenReturn("Role assigned successfully");

        mockMvc.perform(post("/user-api/admin/assign-role")
                        .param("email", email)
                        .param("roleName", roleName))
                .andExpect(status().isOk())
                .andExpect(content().string("Role assigned successfully"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void deleteUserFromAdminPageTest() throws Exception {
        Long userId = 1L;
        when(userRestClient.deleteUserByIdFromAdminPage(userId)).thenReturn("User deleted");

        mockMvc.perform(delete("/user-api/admin/users/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("User deleted"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void blockUserFromAdminPageTest() throws Exception {
        when(userRestClient.blockUserByIdFromAdminPage(anyLong()))
                .thenReturn("User blocked successfully");

        mockMvc.perform(post("/user-api/admin/users/block/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("User blocked successfully"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void unblockUserFromAdminPageTest() throws Exception {
        when(userRestClient.unblockUserByIdFromAdminPage(anyLong()))
                .thenReturn("User unblocked successfully");

        mockMvc.perform(post("/user-api/admin/users/unblock/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("User unblocked successfully"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void getUserLogsTest() throws Exception {
        when(userRestClient.getUserLogsFromAdminPage())
                .thenReturn(java.util.List.of("Log1", "Log2"));

        mockMvc.perform(get("/user-api/admin/logs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("[\"Log1\", \"Log2\"]"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void uploadAvatarTest() throws Exception {
        when(userRestClient.uploadAvatar(anyString(), any()))
                .thenReturn("Avatar uploaded successfully");

        mockMvc.perform(multipart("/user-api/profile/avatar/testuser")
                        .file("file", "test-content".getBytes()))
                .andExpect(status().isOk())
                .andExpect(content().string("Avatar uploaded successfully"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void updateProfileTest() throws Exception {
        when(userRestClient.updateProfile(anyString(), anyString()))
                .thenReturn("Profile updated successfully");

        mockMvc.perform(put("/user-api/profile/update")
                        .param("name", "John Doe")
                        .param("address", "123 Main St")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Profile updated successfully"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void userForgotPasswordTest() throws Exception {
        when(userRestClient.forgotPassword(anyString()))
                .thenReturn("Password reset email sent");

        mockMvc.perform(post("/user-api/user/forgot-password")
                        .param("email", "test@example.com")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Password reset email sent"));
    }
}
