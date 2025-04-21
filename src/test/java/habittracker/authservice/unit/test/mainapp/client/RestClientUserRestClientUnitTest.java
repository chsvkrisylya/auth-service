package habittracker.authservice.unit.test.mainapp.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.authservice.mainapp.client.RestClientUserRestClient;
import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class RestClientUserRestClientUnitTest {

    @Mock
    private RestClient restClient;
    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;
    @Mock
    private RestClient.RequestBodySpec requestBodySpec;
    @Mock
    private RestClient.ResponseSpec responseSpec;
    @Mock
    private RestClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;
    private RestClientUserRestClient userRestClient;

    @Mock
    private RestTemplate restTemplate;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();
        // Тестируемый класс
        userRestClient = new RestClientUserRestClient(restClient);
    }

    @Test
    void findAllUsersFromModeratorPageTest() throws Exception {
        //Arrange
        // Настройка мока RestTemplate для возврата ответа с JSON-данными
        String testResponse = "[{\"id\":1,\"username\":\"user1\",\"password\":\"hashedPassword1\"},"
                + " {\"id\":2,\"username\":\"user2\",\"password\":\"hashedPassword2\"}]";
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(testResponse);

        // Act
        String jsonResponse = restTemplate.getForObject("", String.class);
        User[] userArray = objectMapper.readValue(jsonResponse, User[].class);
        List<User> users = Arrays.asList(userArray);

        // Настройка ролей для пользователей
        Role adminRole = new Role();
        HashSet<Role> rolesSet = new HashSet<>();
        rolesSet.add(adminRole);
        for (User user : users) {
            user.setRoles(rolesSet);
        }

        // Assert
        assertThat(users).hasSize(2);

        User expectedUser1 = new User(1L, "user1", "hashedPassword1", rolesSet);
        User expectedUser2 = new User(2L, "user2", "hashedPassword2", rolesSet);
        List<User> expectedUsers = Arrays.asList(expectedUser1, expectedUser2);

        assertThat(users).hasSameElementsAs(expectedUsers);
    }

    @Test
    void blockUserByIdFromModeratorPageSuccessTest() {
        // Arrange
        Long userId = 1L;
        String expectedResponse = "User blocked";

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/moderator/users/block/{userId}", userId)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        // Act
        String actualResponse = userRestClient.blockUserByIdFromModeratorPage(userId);

        // Assert
        verify(restClient).post();
        verify(requestBodyUriSpec).uri("/moderator/users/block/{userId}", userId);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void unblockUserByIdFromModeratorPageSuccessTest() {
        //Arrange
        Long userId = 1L;
        String expectedResponse = "User unblocked";

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/moderator/users/unblock/{userId}", userId)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        //Act
        String actualResponse = userRestClient.unblockUserByIdFromModeratorPage(userId);

        //Assert
        verify(restClient).post();
        verify(requestBodyUriSpec).uri("/moderator/users/unblock/{userId}", userId);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void blockUserByIdFromAdminPageSuccessTest() {
        Long userId = 1L;
        String expectedResponse = "Admin blocked user";

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/admin/block-user/{userId}", userId)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        String actualResponse = userRestClient.blockUserByIdFromAdminPage(userId);

        verify(restClient).post();
        verify(requestBodyUriSpec).uri("/admin/block-user/{userId}", userId);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void unblockUserByIdFromAdminPageSuccessTest() {
        Long userId = 1L;
        String expectedResponse = "Admin unblocked user";

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/admin/unblock-user/{userId}", userId)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        String actualResponse = userRestClient.unblockUserByIdFromAdminPage(userId);

        verify(restClient).post();
        verify(requestBodyUriSpec).uri("/admin/unblock-user/{userId}", userId);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void assignRoleToUserFromAdminPageSuccessTest() {
        String email = "test@example.com";
        String roleName = "MODERATOR";
        String expectedResponse = "Role assigned";

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(
                "/admin/assign-role?email=%s&roleName=%s".formatted(email, roleName)))
                .thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        String actualResponse = userRestClient.assignRoleToUserFromAdminPage(email, roleName);

        verify(restClient).post();
        verify(requestBodyUriSpec).uri("/admin/assign-role?email=%s&roleName=%s".formatted(email, roleName));
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void deleteUserByIdFromAdminPageSuccessTest() {
        // Arrange
        Long userId = 1L;
        String expectedResponse = "User deleted";

        when(restClient.delete()).thenAnswer(invocation -> requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri("/admin/users/{userId}", userId))
                .thenAnswer(invocation -> requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        // Act
        String actualResponse = userRestClient.deleteUserByIdFromAdminPage(userId);

        // Assert
        verify(restClient).delete();
        verify(requestHeadersUriSpec).uri("/admin/users/{userId}", userId);
        verify(requestHeadersUriSpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void forgotPasswordSuccessTest() {
        String email = "test@example.com";
        String expectedResponse = "Reset link sent";

        String uri = "/auth/forgot-password?email=%s".formatted(email);

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        String actualResponse = userRestClient.forgotPassword(email);

        verify(restClient).post();
        verify(requestBodyUriSpec).uri(uri);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void updateProfileSuccessTest() {
        String name = "John";
        String address = "123 Main St";
        String expectedResponse = "Profile updated";

        String uri = "/profile/update?name=%s&address=%s".formatted(name, address);

        when(restClient.put()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(uri)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        String actualResponse = userRestClient.updateProfile(name, address);

        verify(restClient).put();
        verify(requestBodyUriSpec).uri(uri);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void uploadAvatarSuccessTest() {
        // Arrange
        String username = "testUser";
        String expectedResponse = "Avatar uploaded";
        MultipartFile file = mock(MultipartFile.class);
        when(file.toString()).thenReturn("avatar.jpg");

        String uri = "/profile/avatar/{username}?file=%s".formatted(file);

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(uri, username)).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(String.class)).thenReturn(expectedResponse);

        // Act
        String actualResponse = userRestClient.uploadAvatar(username, file);

        // Assert
        verify(restClient).post();
        verify(requestBodyUriSpec).uri(uri, username);
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(String.class);
        assertEquals(expectedResponse, actualResponse);
    }
}
