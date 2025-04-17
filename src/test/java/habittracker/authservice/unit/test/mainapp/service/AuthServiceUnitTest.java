package habittracker.authservice.unit.test.mainapp.service;

import habittracker.authservice.mainapp.entity.JwtRequest;
import habittracker.authservice.mainapp.entity.JwtResponse;
import habittracker.authservice.mainapp.repository.UserServiceClient;
import habittracker.authservice.mainapp.service.AuthService;
import habittracker.authservice.mainapp.service.JwtProvider;
import feign.FeignException;
import io.jsonwebtoken.Claims;
import jakarta.security.auth.message.AuthException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.lang.reflect.Field;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceUnitTest {

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private JwtProvider jwtProvider;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Логин с неверными учетными данными
    @Test
    void loginShouldThrowAuthExceptionWhenCredentialsAreInvalid() {
        JwtRequest request = new JwtRequest("testUser", "wrongPassword");
        when(userServiceClient.verifyCredentials("testUser", "wrongPassword"))
                .thenThrow(FeignException.Unauthorized.class);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(AuthException.class)
                .hasMessage("Invalid credentials");
    }

    // Логин, когда пользователь не найден
    @Test
    void loginShouldThrowAuthExceptionWhenUserNotFound() {
        JwtRequest request = new JwtRequest("testUser", "password");
        when(userServiceClient.verifyCredentials("testUser", "password"))
                .thenThrow(FeignException.NotFound.class);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(AuthException.class)
                .hasMessage("User not found");
    }

    // Получение access-токена с невалидным refresh-токеном
    @Test
    void getAccessTokenShouldReturnNullWhenRefreshTokenIsInvalid() {
        when(jwtProvider.validateRefreshToken("invalidToken")).thenReturn(false);

        JwtResponse response;
        try {
            response = authService.getAccessToken("invalidToken");
        } catch (AuthException e) {
            throw new RuntimeException("Unexpected AuthException in test", e);
        }

        assertThat(response.getAccessToken()).isNull();
        assertThat(response.getRefreshToken()).isNull();
    }

    // Получение refresh-токена, когда пользователь не найден
    @Test
    void getRefreshTokenShouldThrowAuthExceptionWhenUserNotFound() throws NoSuchFieldException, IllegalAccessException {
        when(jwtProvider.validateRefreshToken("validToken")).thenReturn(true);
        when(jwtProvider.getRefreshClaims("validToken")).thenReturn(mock(Claims.class));
        when(jwtProvider.getRefreshClaims("validToken").getSubject()).thenReturn("testUser");

        Field refreshStorageField = AuthService.class.getDeclaredField("refreshStorage");
        refreshStorageField.setAccessible(true);
        Map<String, String> refreshStorage = (Map<String, String>) refreshStorageField.get(authService);
        refreshStorage.put("testUser", "validToken");

        when(userServiceClient.getUserByUsername("testUser"))
                .thenThrow(new UsernameNotFoundException("User not found"));

        assertThatThrownBy(() -> authService.getRefreshToken("validToken"))
                .isInstanceOf(AuthException.class)
                .hasMessage("User not found");
    }
}