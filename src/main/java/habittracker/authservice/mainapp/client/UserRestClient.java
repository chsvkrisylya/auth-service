package habittracker.authservice.mainapp.client;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserRestClient {

    String assignRoleToUserFromAdminPage(String email, String roleName);

    String deleteUserByIdFromAdminPage(Long id);

    String blockUserByIdFromAdminPage(Long id);

    String unblockUserByIdFromAdminPage(Long id);

    List<Object> getUserLogsFromAdminPage();

    List<Object> findAllUsersFromModeratorPage();

    String blockUserByIdFromModeratorPage(Long id);

    String unblockUserByIdFromModeratorPage(Long id);

    String uploadAvatar(String username, MultipartFile file);

    String updateProfile(String name, String address);

    String forgotPassword(String email);

}
