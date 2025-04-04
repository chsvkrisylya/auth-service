package habittracker.authservice.mainapp.service;

import habittracker.authservice.mainapp.entity.JwtAuthentication;
import habittracker.authservice.mainapp.entity.JwtRequest;
import habittracker.authservice.mainapp.entity.JwtResponse;
import habittracker.authservice.mainapp.entity.User;
import habittracker.authservice.mainapp.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.security.auth.message.AuthException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JpaUserDetailsService userDetailsService;
    private final Map<String, String> refreshStorage = new HashMap<>();
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    private static final String ERROR_NOT_FOUND_USER = "User not found";

    public JwtResponse login(@NonNull JwtRequest authRequest) throws AuthException {
        try {
            // Сначала получаем UserDetails для аутентификации
            UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());

            // Проверяем пароль
            if (!passwordEncoder.matches(authRequest.getPassword(), userDetails.getPassword())) {
                throw new AuthException("Password is incorrect");
            }

            // Затем получаем наш User из репозитория
            User user = userRepository.findByUsername(authRequest.getUsername())
                    .orElseThrow(() -> new AuthException(ERROR_NOT_FOUND_USER));

            // Генерируем токены
            final String accessToken = jwtProvider.generateAccessToken(user);
            final String refreshToken = jwtProvider.generateRefreshToken(user);

            refreshStorage.put(user.getUsername(), refreshToken);
            return new JwtResponse(accessToken, refreshToken);
        } catch (UsernameNotFoundException e) {
            throw new AuthException(ERROR_NOT_FOUND_USER);
        }
    }

    public JwtResponse getAccessToken(@NonNull String refreshToken) throws AuthException {
        try {
            // 1. Валидация refresh-токена
            if (!jwtProvider.validateRefreshToken(refreshToken)) {
                return new JwtResponse(null, null);
            }

            // 2. Получение claims из токена
            final Claims claims = jwtProvider.getRefreshClaims(refreshToken);
            final String username = claims.getSubject();

            // 3. Проверка существования refresh-токена в хранилище
            final String savedRefreshToken = refreshStorage.get(username);
            if (savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
                return new JwtResponse(null, null);
            }

            // 4. Загрузка пользователя (без Optional, так как loadUserByUsername бросает исключение)
            UserDetails user = userDetailsService.loadUserByUsername(username);

            // 5. Генерация нового access-токена
            final String newAccessToken = jwtProvider.generateAccessToken(user);

            return new JwtResponse(newAccessToken, null);

        } catch (UsernameNotFoundException e) {
            throw new AuthException(ERROR_NOT_FOUND_USER);
        } catch (Exception e) {
            throw new AuthException("Failed to refresh token: " + e.getMessage());
        }
    }

    public JwtResponse refresh(@NonNull String refreshToken) throws AuthException {
        // 1. Валидация refresh токена
        if (!jwtProvider.validateRefreshToken(refreshToken)) {
            throw new AuthException("Invalid refresh token");
        }

        // 2. Получение данных из токена
        final Claims claims = getRefreshTokenClaims(refreshToken);
        final String username = claims.getSubject();

        // 3. Проверка существования токена в хранилище
        validateTokenInStorage(refreshToken, username);

        // 4. Загрузка пользователя
        final User user = loadUser(username);

        // 5. Генерация новых токенов
        return generateNewTokens(user, username);
    }

    private Claims getRefreshTokenClaims(String refreshToken) throws AuthException {
        try {
            return jwtProvider.getRefreshClaims(refreshToken);
        } catch (JwtException e) {
            throw new AuthException("Invalid token claims: " + e.getMessage());
        }
    }

    private void validateTokenInStorage(String refreshToken, String username) throws AuthException {
        final String savedRefreshToken = refreshStorage.get(username);
        if (savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
            throw new AuthException("Refresh token mismatch");
        }
    }

    private User loadUser(String username) throws AuthException {
        try {
            return (User) userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException e) {
            refreshStorage.remove(username);
            throw new AuthException(ERROR_NOT_FOUND_USER);
        }
    }

    private JwtResponse generateNewTokens(User user, String username) throws AuthException {
        try {
            final String newAccessToken = jwtProvider.generateAccessToken(user);
            final String newRefreshToken = jwtProvider.generateRefreshToken(user);
            refreshStorage.put(username, newRefreshToken);
            return new JwtResponse(newAccessToken, newRefreshToken);
        } catch (JwtException e) {
            throw new AuthException("Token generation failed: " + e.getMessage());
        }
    }

    public JwtAuthentication getAuthInfo() {
        return (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
    }
}
