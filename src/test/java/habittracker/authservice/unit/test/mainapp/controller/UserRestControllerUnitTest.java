package habittracker.authservice.unit.test.mainapp.controller;

import habittracker.authservice.mainapp.client.UserRestClient;
import habittracker.authservice.mainapp.controller.UserRestController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserRestControllerUnitTest {

    @Mock
    private UserRestClient userRestClient;

    @InjectMocks
    private UserRestController userRestController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userRestController).build();
    }

    @Test
    void assignRoleFromAdminPageTest() throws Exception {
        String email = "user@example.com";
        String roleName = "ROLE_USER";
        when(userRestClient.assignRoleToUserFromAdminPage(email, roleName)).thenReturn("Role assigned");

        mockMvc.perform(post("/user-api/admin/assign-role")
                        .param("email", email)
                        .param("roleName", roleName))
                .andExpect(status().isOk())
                .andExpect(content().string("Role assigned"));
    }

    @Test
    void deleteUserFromAdminPageTest() throws Exception {
        Long userId = 1L;
        when(userRestClient.deleteUserByIdFromAdminPage(userId)).thenReturn("User deleted");

        mockMvc.perform(delete("/user-api/admin/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string("User deleted"));
    }

    @Test
    void blockUserFromAdminPageTest() throws Exception {
        Long userId = 1L;
        when(userRestClient.blockUserByIdFromAdminPage(userId)).thenReturn("User blocked");

        mockMvc.perform(post("/user-api/admin/users/block/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string("User blocked"));
    }

    @Test
    void unblockUserFromAdminPageTest() throws Exception {
        Long userId = 1L;
        when(userRestClient.unblockUserByIdFromAdminPage(userId)).thenReturn("User unblocked");

        mockMvc.perform(post("/user-api/admin/users/unblock/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string("User unblocked"));
    }

    @Test
    void getUserLogsTest() throws Exception {
        when(userRestClient.getUserLogsFromAdminPage()).thenReturn(List.of("Log1", "Log2"));

        mockMvc.perform(get("/user-api/admin/logs"))
                .andExpect(status().isOk());
    }

    @Test
    void getUserListFromModeratorPageTest() throws Exception {
        when(userRestClient.findAllUsersFromModeratorPage()).thenReturn(List.of("User1", "User2"));

        mockMvc.perform(get("/user-api/moderator/users"))
                .andExpect(status().isOk());
    }

    @Test
    void blockUserFromModeratorPageTest() throws Exception {
        Long userId = 1L;
        when(userRestClient.blockUserByIdFromModeratorPage(userId)).thenReturn("User blocked");

        mockMvc.perform(post("/user-api/moderator/users/block/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string("User blocked"));
    }

    @Test
    void unblockUserFromModeratorPageTest() throws Exception {
        Long userId = 1L;
        when(userRestClient.unblockUserByIdFromModeratorPage(userId)).thenReturn("User unblocked");

        mockMvc.perform(post("/user-api/moderator/users/unblock/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(content().string("User unblocked"));
    }

    @Test
    void uploadAvatarTest() throws Exception {
        String username = "testUser";
        MockMultipartFile file = new MockMultipartFile("file", "avatar.jpg", MediaType.IMAGE_JPEG_VALUE,
                "test image".getBytes());
        when(userRestClient.uploadAvatar(eq(username), any())).thenReturn("Avatar uploaded");

        mockMvc.perform(multipart("/user-api/profile/avatar/{username}", username)
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("Avatar uploaded"));
    }

    @Test
    void updateProfileTest() throws Exception {
        String name = "John Doe";
        String address = "123 Example St";
        when(userRestClient.updateProfile(name, address)).thenReturn("Profile updated");

        mockMvc.perform(put("/user-api/profile/update")
                        .param("name", name)
                        .param("address", address))
                .andExpect(status().isOk())
                .andExpect(content().string("Profile updated"));
    }

    @Test
    void userForgotPasswordTest() throws Exception {
        String email = "user@example.com";
        when(userRestClient.forgotPassword(email)).thenReturn("Password reset link sent");

        mockMvc.perform(post("/user-api/user/forgot-password")
                        .param("email", email))
                .andExpect(status().isOk())
                .andExpect(content().string("Password reset link sent"));
    }
}
