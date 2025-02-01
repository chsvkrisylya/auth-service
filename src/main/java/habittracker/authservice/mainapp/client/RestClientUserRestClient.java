package habittracker.authservice.mainapp.client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
public class RestClientUserRestClient implements UserRestClient {

    private final RestClient restClient;

    private final ParameterizedTypeReference<List<Object>> objectTypeReference =
            new ParameterizedTypeReference<>() { };

    @Override
    public List<Object> findAllUsersFromModeratorPage() {
        return restClient
                .get()
                .uri("/moderator/users")
                .retrieve()
                .body(objectTypeReference);
    }

    @Override
    public String blockUserByIdFromModeratorPage(Long id) {
        try {
            return restClient
                    .post()
                    .uri("/moderator/users/block/{userId}", id)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public String unblockUserByIdFromModeratorPage(Long id) {
        try {
            return restClient
                    .post()
                    .uri("/moderator/users/unblock/{userId}", id)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public String assignRoleToUserFromAdminPage(String email, String roleName) {
        try {
            String uri = "/admin/assign-role?email=%s&roleName=%s".formatted(email, roleName);
            return restClient
                    .post()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public String deleteUserByIdFromAdminPage(Long id) {
        try {
            return restClient
                    .delete()
                    .uri("/admin/users/{userId}", id)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public String blockUserByIdFromAdminPage(Long id) {
        try {
            return restClient
                    .post()
                    .uri("/admin/block-user/{userId}", id)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public String unblockUserByIdFromAdminPage(Long id) {
        try {
            return restClient
                    .post()
                    .uri("/admin/unblock-user/{userId}", id)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public List<Object> getUserLogsFromAdminPage() {
        return restClient
                .get()
                .uri("/admin/logs")
                .retrieve()
                .body(objectTypeReference);
    }

    @Override
    public String uploadAvatar(String username, MultipartFile file) {
        try {
            return restClient
                    .post()
                    .uri("/profile/avatar/{username}?file=%s".formatted(file), username)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public String updateProfile(String name, String address) {
        try {
            String uri = "/profile/update?name=%s&address=%s".formatted(name, address);
            return restClient
                    .put()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }

    @Override
    public String forgotPassword(String email) {
        try {
            String uri = "/auth/forgot-password?email=%s".formatted(email);
            return restClient
                    .post()
                    .uri(uri)
                    .retrieve()
                    .body(String.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NoSuchElementException(e);
        }
    }
}
