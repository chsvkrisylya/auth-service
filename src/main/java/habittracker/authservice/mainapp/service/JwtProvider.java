package habittracker.authservice.mainapp.service;

import habittracker.authservice.mainapp.config.JwtSecretProperties;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Date;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
public class JwtProvider {
    private final SecretKey jwtAccessSecret;
    private final SecretKey jwtRefreshSecret;

    @Value("${jwt.expiration.refresh-days}")
    private long refreshTokenValidity;

    @Value("${jwt.expiration.access-minutes}")
    private long accessTokenValidity;

    public JwtProvider(JwtSecretProperties jwtSecretProperties) {
        // Проверка наличия секретов
        if (jwtSecretProperties.getAccess() == null || jwtSecretProperties.getAccess().isBlank()) {
            throw new IllegalArgumentException("Access secret must not be null or empty");
        }
        if (jwtSecretProperties.getRefresh() == null || jwtSecretProperties.getRefresh().isBlank()) {
            throw new IllegalArgumentException("Refresh secret must not be null or empty");
        }

        this.jwtAccessSecret = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecretProperties.getAccess()));
        this.jwtRefreshSecret = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecretProperties.getRefresh()));

        // Установка значений по умолчанию, если свойства не заданы
        this.refreshTokenValidity = this.refreshTokenValidity == 0 ? 30L : this.refreshTokenValidity;
        this.accessTokenValidity = this.accessTokenValidity == 0 ? 5L : this.accessTokenValidity;
    }

    /**
     * Generates JWT access token for authenticated user
     * @param user authenticated user details
     * @return signed JWT access token
     * @throws JwtException if token generation fails
     */
    public String generateAccessToken(@NonNull UserDetails user) {
        try {
            Instant now = Instant.now();
            Instant expiration = now.plus(accessTokenValidity, ChronoUnit.MINUTES);

            return Jwts.builder()
                    .subject(user.getUsername())
                    .issuedAt(Date.from(now))
                    .expiration(Date.from(expiration))
                    .issuer("habit-tracker")  // Добавляем issuer для идентификации
                    .claim("roles", getRoles(user))  // Преобразуем роли в строки
                    .id(UUID.randomUUID().toString())  // Уникальный идентификатор токена
                    .signWith(jwtAccessSecret, Jwts.SIG.HS256)  // Явное указание алгоритма
                    .compact();
        } catch (Exception ex) {
            log.error("Access token generation failed for {}", user.getUsername(), ex);
            throw new JwtException("Access token generation failed", ex);
        }
    }

    private Collection<String> getRoles(UserDetails user) {
        return user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    /**
     * Generates a new refresh token for the user
     * @param user authenticated user
     * @return signed JWT refresh token
     * @throws JwtException if token generation fails
     */
    public String generateRefreshToken(@NonNull UserDetails user) {
        try {
            Instant now = Instant.now();
            Instant expiration = now.plus(refreshTokenValidity, ChronoUnit.DAYS);

            return Jwts.builder()
                    .subject(user.getUsername())
                    .issuedAt(Date.from(now))
                    .expiration(Date.from(expiration))
                    .signWith(jwtRefreshSecret, Jwts.SIG.HS256)  // Явное указание алгоритма
                    .compact();
        } catch (Exception ex) {
            log.error("Failed to generate refresh token for user: {}", user.getUsername(), ex);
            throw new JwtException("Refresh token generation failed", ex);
        }
    }

    public boolean validateAccessToken(@NonNull String accessToken) {
        return validateToken(accessToken, this.jwtAccessSecret);
    }

    public boolean validateRefreshToken(@NonNull String refreshToken) {
        return validateToken(refreshToken, this.jwtRefreshSecret);
    }

    /**
     * Validates JWT token with detailed error logging
     * @param token JWT token to validate
     * @param secret Secret key for verification
     * @return true if token is valid, false otherwise
     */
    private boolean validateToken(@NonNull String token, @NonNull SecretKey secret) {
        try {
            Jwts.parser()
                    .verifyWith(secret)              // Используем новый метод verifyWith()
                    .build()
                    .parseSignedClaims(token);       // Новый метод для проверенных claims
            return true;
        } catch (ExpiredJwtException ex) {
            log.warn("Token expired: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.warn("Unsupported JWT: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.warn("Malformed JWT: {}", ex.getMessage());
        } catch (SecurityException ex) {
            log.warn("Invalid JWT signature: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.warn("JWT claims string is empty: {}", ex.getMessage());
        } catch (Exception ex) {
            log.warn("Unexpected error during token validation: {}", ex.getMessage());
        }
        return false;
    }

    public Claims getAccessClaims(@NonNull String token) {
        return getClaims(token, jwtAccessSecret);
    }

    public Claims getRefreshClaims(@NonNull String token) {
        return getClaims(token, jwtRefreshSecret);
    }

    private Claims getClaims(@NonNull String token, @NonNull Key secret) throws JwtException {
        try {
            return Jwts.parser()
                    .verifyWith((SecretKey) secret)  // Явное указание типа ключа
                    .build()
                    .parseSignedClaims(token)        // Новый метод в JJWT 0.12.x
                    .getPayload();                  // Получение claims
        } catch (MalformedJwtException e) {
            throw new JwtException("Invalid JWT token: " + e.getMessage(), e);
        } catch (ExpiredJwtException e) {
            throw new JwtException("JWT token expired", e);
        } catch (UnsupportedJwtException e) {
            throw new JwtException("Unsupported JWT token", e);
        } catch (IllegalArgumentException e) {
            throw new JwtException("JWT claims string is empty", e);
        } catch (ClassCastException e) {
            throw new JwtException("Invalid key type", e);
        }
    }

    public String getCurrentToken() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes)
                    RequestContextHolder.currentRequestAttributes();
            String header = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);

            if (header != null && header.startsWith("Bearer ")) {
                return header.substring(7);
            }
            log.warn("No Bearer token found in request");
            return null;
        } catch (IllegalStateException e) {
            log.warn("No request context available");
            return null;
        }
    }
}
