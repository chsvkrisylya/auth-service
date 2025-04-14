package habittracker.authservice.mainapp.service;

import feign.FeignException;
import habittracker.authservice.mainapp.dto.UserDto;
import habittracker.authservice.mainapp.entity.JwtAuthentication;
import habittracker.authservice.mainapp.entity.JwtRequest;
import habittracker.authservice.mainapp.entity.JwtResponse;
import habittracker.authservice.mainapp.repository.UserServiceClient;
import io.jsonwebtoken.Claims;
import jakarta.security.auth.message.AuthException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final JpaUserDetailsService userDetailsService;
    private final UserServiceClient userServiceClient;
    private final Map<String, String> refreshStorage = new HashMap<>();
    private final JwtProvider jwtProvider;

    private static final String ERROR_NOT_FOUND_USER = "User not found";

    public JwtResponse login(@NonNull JwtRequest authRequest) throws AuthException {
        try {
            // 1. Запрашиваем пользователя из User Service с проверкой credentials
            UserDto userDto = userServiceClient.verifyCredentials(
                    authRequest.getUsername(),
                    authRequest.getPassword()
            );
            // 2. Создаем UserDetails для Spring Security
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                    .withUsername(userDto.username())
                    .password("") // Пароль уже проверен в User Service
                    .authorities(userDto.roles().toArray(new String[0]))
                    .build();

            // 3. Генерируем токены
            final String accessToken = jwtProvider.generateAccessToken(userDetails);
            final String refreshToken = jwtProvider.generateRefreshToken(userDetails);

            // 4. Сохраняем refresh токен
            refreshStorage.put(authRequest.getUsername(), refreshToken);

            return new JwtResponse(accessToken, refreshToken);

        } catch (FeignException.NotFound e) {
            throw new AuthException(ERROR_NOT_FOUND_USER);
        } catch (FeignException.Unauthorized e) {
            throw new AuthException("Invalid credentials");
        } catch (Exception e) {
            throw new AuthException("Authentication failed: " + e.getMessage());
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
            UserDto user = userServiceClient.getUserByUsername(username);

            // 5. Создаем UserDetails для Spring Security
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                    .withUsername(user.username())
                    .password("") // Пароль уже проверен в User Service
                    .authorities(user.roles().toArray(new String[0]))
                    .build();
            // 6. Генерация нового access-токена
            final String newAccessToken = jwtProvider.generateAccessToken(userDetails);

            return new JwtResponse(newAccessToken, null);

        } catch (UsernameNotFoundException e) {
            throw new AuthException(ERROR_NOT_FOUND_USER);
        } catch (Exception e) {
            throw new AuthException("Failed to refresh token: " + e.getMessage());
        }
    }

    public JwtResponse getRefreshToken(@NonNull String refreshToken) throws AuthException {
        try {
            // 1. Валидация refresh-токена
            if (!jwtProvider.validateRefreshToken(refreshToken)) {
                return new JwtResponse(null, null);
            }

            // 3. Получение claims из токена
            final Claims claims = jwtProvider.getRefreshClaims(refreshToken);
            final String username = claims.getSubject();

            // 3. Проверка существования refresh-токена в хранилище
            final String savedRefreshToken = refreshStorage.get(username);
            if (savedRefreshToken == null || !savedRefreshToken.equals(refreshToken)) {
                return new JwtResponse(null, null);
            }

            // 4. Загрузка пользователя (без Optional, так как loadUserByUsername бросает исключение)
            UserDto user = userServiceClient.getUserByUsername(username);

            // 5. Создаем UserDetails для Spring Security
            UserDetails userDetails = org.springframework.security.core.userdetails.User
                    .withUsername(user.username())
                    .password("") // Пароль уже проверен в User Service
                    .authorities(user.roles().toArray(new String[0]))
                    .build();

            // 6. Генерация новых токенов
            String newAccessToken = jwtProvider.generateAccessToken(userDetails);
            String newRefreshToken = jwtProvider.generateRefreshToken(userDetails);

            // 7. Атомарное обновление хранилища
            refreshStorage.replace(username, refreshToken, newRefreshToken);

            // 8. Возвращаем токены
            return new JwtResponse(newAccessToken, newRefreshToken);

        } catch (UsernameNotFoundException e) {
            throw new AuthException(ERROR_NOT_FOUND_USER);
        } catch (Exception e) {
            throw new AuthException("Failed to refresh token: " + e.getMessage());
        }
    }

    public JwtAuthentication getAuthInfo() {
        return (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
    }
}
