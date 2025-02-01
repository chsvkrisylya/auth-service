package habittracker.authservice.mainapp.controller;

import habittracker.authservice.mainapp.client.UserRestClient;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user-api")
public class UserRestController {

    private final UserRestClient userRestClient;

    @PostMapping("/admin/assign-role")
    public String assignRoleFromAdminPage(@RequestParam String email, @RequestParam String roleName) {
        return userRestClient.assignRoleToUserFromAdminPage(email, roleName);
    }

    @DeleteMapping("/admin/users/{userId:\\d+}")
    public String deleteUserFromAdminPage(@PathVariable Long userId) {
        return userRestClient.deleteUserByIdFromAdminPage(userId);
    }

    @PostMapping("/admin/users/block/{userId:\\d+}")
    public String blockUserFromAdminPage(@PathVariable Long userId) {
        return userRestClient.blockUserByIdFromAdminPage(userId);
    }

    @PostMapping("/admin/users/unblock/{userId:\\d+}")
    public String unblockUserFromAdminPage(@PathVariable Long userId) {
        return userRestClient.unblockUserByIdFromAdminPage(userId);
    }

    @GetMapping("/admin/logs")
    public Iterable<Object> getUserLogs() {
        return userRestClient.getUserLogsFromAdminPage();
    }

    @GetMapping("/moderator/users")
    public Iterable<Object> getUserListFromModeratorPage() {
        return userRestClient.findAllUsersFromModeratorPage();
    }

    @PostMapping("/moderator/users/block/{userId:\\d+}")
    public String blockUserFromModeratorPage(@PathVariable Long userId) {
        return userRestClient.blockUserByIdFromModeratorPage(userId);
    }

    @PostMapping("/moderator/users/unblock/{userId:\\d+}")
    public String unblockUserFromModeratorPage(@PathVariable Long userId) {
        return userRestClient.unblockUserByIdFromModeratorPage(userId);
    }

    @PostMapping("/profile/avatar/{username}")
    public String uploadAvatar(@PathVariable String username, @RequestParam("file") MultipartFile file) {
        return userRestClient.uploadAvatar(username, file);
    }

    @PutMapping("/profile/update")
    public String updateProfile(@RequestParam String name, @RequestParam String address) {
        return userRestClient.updateProfile(name, address);
    }

    @PostMapping("/user/forgot-password")
    public String userForgotPassword(@RequestParam String email) {
        return userRestClient.forgotPassword(email);
    }
}
