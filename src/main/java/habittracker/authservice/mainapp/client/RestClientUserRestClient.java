package habittracker.authservice.mainapp.client;

import habittracker.authservice.mainapp.dto.RoleDTO;
import habittracker.authservice.mainapp.service.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.NoSuchElementException;

@RequiredArgsConstructor
public class RestClientUserRestClient implements UserRestClient {

    private final RestClient restClient;
    private final JwtProvider jwtProvider;

    private final ParameterizedTypeReference<List<Object>> objectTypeReference =
            new ParameterizedTypeReference<>() {
            };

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
    public String assignRoleToUserFromAdminPage(String email, Long role) {
        RoleDTO roleDTO = getRoleData(role);

        String path = UriComponentsBuilder.fromPath("/admin/assign-role")
                .queryParam("email", email)
                .queryParam("roleName", roleDTO.getName())
                .build()
                .toUriString();

        return restClient.post()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtProvider.getCurrentToken())
                .retrieve()
                .body(String.class);
    }

    private RoleDTO getRoleData(Long roleId) {
        switch (roleId.intValue()) {
            case 1:
                return new RoleDTO(1L, "USER");
            case 2:
                return new RoleDTO(2L, "ADMIN");
            default:
                throw new IllegalArgumentException("Unknown role ID");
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
            String uri = "http://localhost:57870/api/auth/forgot-password?email=%s".formatted(email);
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
