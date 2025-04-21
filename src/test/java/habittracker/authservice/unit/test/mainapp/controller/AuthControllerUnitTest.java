package habittracker.authservice.unit.test.mainapp.controller;

import habittracker.authservice.mainapp.controller.AuthController;
import habittracker.authservice.mainapp.entity.JwtRequest;
import habittracker.authservice.mainapp.entity.JwtResponse;
import habittracker.authservice.mainapp.entity.RefreshJwtRequest;
import habittracker.authservice.mainapp.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

class AuthControllerUnitTest {

    @InjectMocks
    private AuthController authController;

    @Mock
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void loginShouldReturnJwtResponseWhenValidCredentials() throws Exception {
        // Arrange
        JwtRequest authRequest = new JwtRequest("username", "password");
        JwtResponse mockJwtResponse = new JwtResponse("accessToken", "refreshToken");
        when(authService.login(authRequest)).thenReturn(mockJwtResponse);

        // Act
        ResponseEntity<JwtResponse> response = authController.login(authRequest);

        // Assert
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getAccessToken()).isEqualTo("accessToken");
        assertThat(response.getBody().getRefreshToken()).isEqualTo("refreshToken");

        verify(authService, times(1)).login(authRequest);
    }

    @Test
    void getNewAccessTokenShouldReturnJwtResponseWhenValidRefreshToken() throws Exception {
        // Arrange
        RefreshJwtRequest refreshJwtRequest = new RefreshJwtRequest("validRefreshToken");
        JwtResponse mockJwtResponse = new JwtResponse("newAccessToken", "existingRefreshToken");
        when(authService.getAccessToken("validRefreshToken")).thenReturn(mockJwtResponse);

        // Act
        ResponseEntity<JwtResponse> response = authController.getNewAccessToken(refreshJwtRequest);

        // Assert
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getAccessToken()).isEqualTo("newAccessToken");
        assertThat(response.getBody().getRefreshToken()).isEqualTo("existingRefreshToken");

        verify(authService, times(1)).getAccessToken("validRefreshToken");
    }

    @Test
    void getNewRefreshTokenShouldReturnJwtResponseWhenValidRefreshToken() throws Exception {
        // Arrange
        RefreshJwtRequest refreshJwtRequest = new RefreshJwtRequest("validRefreshToken");
        JwtResponse mockJwtResponse = new JwtResponse("existingAccessToken", "newRefreshToken");
        when(authService.getRefreshToken("validRefreshToken")).thenReturn(mockJwtResponse);

        // Act
        ResponseEntity<JwtResponse> response = authController.getNewRefreshToken(refreshJwtRequest);

        // Assert
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getAccessToken()).isEqualTo("existingAccessToken");
        assertThat(response.getBody().getRefreshToken()).isEqualTo("newRefreshToken");

        verify(authService, times(1)).getRefreshToken("validRefreshToken");
    }

    @Test
    void loginShouldThrowExceptionWhenInvalidCredentials() throws Exception {
        // Arrange
        JwtRequest authRequest = new JwtRequest("invalidUsername", "invalidPassword");
        when(authService.login(authRequest))
                .thenThrow(new jakarta.security.auth.message.AuthException("Invalid credentials"));

        // Act & Assert
        Throwable thrown = catchThrowable(() -> authController.login(authRequest));
        assertThat(thrown).isInstanceOf(jakarta.security.auth.message.AuthException.class)
                .hasMessageContaining("Invalid credentials");

        verify(authService, times(1)).login(authRequest);
    }

    @Test
    void getNewAccessTokenShouldThrowExceptionWhenInvalidRefreshToken() throws Exception {
        // Arrange
        RefreshJwtRequest refreshJwtRequest = new RefreshJwtRequest("invalidRefreshToken");
        when(authService.getAccessToken("invalidRefreshToken"))
                .thenThrow(new jakarta.security.auth.message.AuthException("Invalid refresh token"));

        // Act & Assert
        Throwable thrown = catchThrowable(() -> authController.getNewAccessToken(refreshJwtRequest));
        assertThat(thrown).isInstanceOf(jakarta.security.auth.message.AuthException.class)
                .hasMessageContaining("Invalid refresh token");

        verify(authService, times(1)).getAccessToken("invalidRefreshToken");
    }

    @Test
    void getNewRefreshTokenShouldThrowExceptionWhenInvalidRefreshToken() throws Exception {
        // Arrange
        RefreshJwtRequest refreshJwtRequest = new RefreshJwtRequest("invalidRefreshToken");
        when(authService.getRefreshToken("invalidRefreshToken"))
                .thenThrow(new jakarta.security.auth.message.AuthException("Invalid refresh token"));

        // Act & Assert
        Throwable thrown = catchThrowable(() -> authController.getNewRefreshToken(refreshJwtRequest));
        assertThat(thrown).isInstanceOf(jakarta.security.auth.message.AuthException.class)
                .hasMessageContaining("Invalid refresh token");

        verify(authService, times(1)).getRefreshToken("invalidRefreshToken");
    }
}