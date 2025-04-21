package habittracker.authservice.mainapp.controller;

import habittracker.authservice.mainapp.client.UserRestClient;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/admin/assign-role")
    public String assignRoleFromAdminPage(@RequestParam String email, @RequestParam String roleName) {
        return userRestClient.assignRoleToUserFromAdminPage(email, roleName);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/admin/users/{userId:\\d+}")
    public String deleteUserFromAdminPage(@PathVariable Long userId) {
        return userRestClient.deleteUserByIdFromAdminPage(userId);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/admin/users/block/{userId:\\d+}")
    public String blockUserFromAdminPage(@PathVariable Long userId) {
        return userRestClient.blockUserByIdFromAdminPage(userId);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/admin/users/unblock/{userId:\\d+}")
    public String unblockUserFromAdminPage(@PathVariable Long userId) {
        return userRestClient.unblockUserByIdFromAdminPage(userId);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/logs")
    public Iterable<Object> getUserLogs() {
        return userRestClient.getUserLogsFromAdminPage();
    }

    @PreAuthorize("hasAuthority('MODERATOR')")
    @GetMapping("/moderator/users")
    public Iterable<Object> getUserListFromModeratorPage() {
        return userRestClient.findAllUsersFromModeratorPage();
    }

    @PreAuthorize("hasAuthority('MODERATOR')")
    @PostMapping("/moderator/users/block/{userId:\\d+}")
    public String blockUserFromModeratorPage(@PathVariable Long userId) {
        return userRestClient.blockUserByIdFromModeratorPage(userId);
    }

    @PreAuthorize("hasAuthority('MODERATOR')")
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

    @PreAuthorize("hasAuthority('USER')")
    @PostMapping("/user/forgot-password")
    public String userForgotPassword(@RequestParam String email) {
        return userRestClient.forgotPassword(email);
    }
}
