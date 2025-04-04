package habittracker.authservice.unit.test.mainapp.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

class RestClientUserRestClientUnitTest {

    @Mock
    private RestTemplate restTemplate;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();

        // Настройка мока RestTemplate для возврата ответа с JSON-данными
        String jsonResponse = "[{\"id\":1,\"username\":\"user1\",\"password\":\"hashedPassword1\"},"
                + " {\"id\":2,\"username\":\"user2\",\"password\":\"hashedPassword2\"}]";
        when(restTemplate.getForObject(anyString(), eq(String.class))).thenReturn(jsonResponse);
    }

    @Test
    void findAllUsersFromModeratorPageTest() throws Exception {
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
}
