package habittracker.authservice.unit.test.mainapp.service;

import habittracker.authservice.mainapp.config.JwtSecretProperties;
import habittracker.authservice.mainapp.service.JwtProvider;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.when;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtProviderUnitTest {

    @Mock
    private JwtSecretProperties jwtSecretProperties;

    private JwtProvider jwtProvider;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        userDetails = new User("testUser", "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER")));

        when(jwtSecretProperties.getAccess()).thenReturn("abcdefghijklmnopqrstuvwxyz1234567890a1bcdef");
        when(jwtSecretProperties.getRefresh()).thenReturn("1uvwxyz1234567890abcdefabcdefghijklmnopqrst");

        jwtProvider = new JwtProvider(jwtSecretProperties);
    }

    private static Stream<Arguments> provideInvalidTokens() {
        return Stream.of(
                Arguments.of(new ExpiredJwtException(null, null, "Test message")),
                Arguments.of(new UnsupportedJwtException("Test message")),
                Arguments.of(new MalformedJwtException("Test message")),
                Arguments.of(new SecurityException("Test message")),
                Arguments.of(new IllegalArgumentException("Test message")),
                Arguments.of(new RuntimeException("Test message"))
        );
    }

    private static Stream<Arguments> provideInvalidClaims() {
        return Stream.of(
                Arguments.of(new IllegalArgumentException("Test message"),
                        "JWT claims string is empty"),
                Arguments.of(new ExpiredJwtException(null, null, "Test message"), "JWT token expired"),
                Arguments.of(new UnsupportedJwtException("Test message"), "Unsupported JWT token"),
                Arguments.of(new MalformedJwtException("Test message"), "Invalid JWT token: Test message"),
                Arguments.of(new ClassCastException("Test message"), "Invalid key type")
                );
    }

    @Test
    void constructorShouldThrowExceptionWhenAccessIsNullTest() {
        when(jwtSecretProperties.getAccess()).thenReturn(null);

        assertThatThrownBy(() -> new JwtProvider(jwtSecretProperties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Access secret must not be null or empty");
    }

    @Test
    void constructorShouldThrowExceptionWhenRefreshIsNullTest() {
        when(jwtSecretProperties.getRefresh()).thenReturn(null);

        assertThatThrownBy(() -> new JwtProvider(jwtSecretProperties))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Refresh secret must not be null or empty");
    }

    @Test
    void shouldGenerateValidAccessTokenTest() {
        String accessToken = jwtProvider.generateAccessToken(userDetails);
        Claims claims = jwtProvider.getAccessClaims(accessToken);

        assertThat(accessToken).isNotBlank();
        assertThat(claims)
                .containsEntry("sub", "testUser")
                .containsEntry("iss", "habit-tracker")
                .containsEntry("roles", List.of("ROLE_USER"));
        assertThat(claims.getId()).isNotBlank();
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
        assertThat(claims.getExpiration().after(claims.getIssuedAt())).isTrue();
        assertThat(jwtProvider.validateAccessToken(accessToken)).isTrue();
    }

    @Test
    void shouldGenerateValidRefreshTokenTest() {
        String refreshToken = jwtProvider.generateRefreshToken(userDetails);
        Claims claims = jwtProvider.getRefreshClaims(refreshToken);

        assertThat(refreshToken).isNotBlank();
        assertThat(claims).containsEntry("sub", "testUser");
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiration()).isNotNull();
        assertThat(jwtProvider.validateRefreshToken(refreshToken)).isTrue();
    }

    @Test
    void shouldThrowExceptionWhenGenerateAccessTokenTest() {
        try (MockedStatic<Jwts> mockedJwts = Mockito.mockStatic(Jwts.class)) {
            mockedJwts.when(Jwts::builder).thenThrow(RuntimeException.class);
            assertThatThrownBy(() -> jwtProvider.generateAccessToken(userDetails))
                    .isInstanceOf(JwtException.class)
                    .hasMessageContaining("Access token generation failed");
        }
    }

    @Test
    void shouldThrowExceptionWhenGenerateRefreshTokenTest() {
        try (MockedStatic<Jwts> mockedJwts = Mockito.mockStatic(Jwts.class)) {
            mockedJwts.when(Jwts::builder).thenThrow(RuntimeException.class);
            assertThatThrownBy(() -> jwtProvider.generateRefreshToken(userDetails))
                    .isInstanceOf(JwtException.class)
                    .hasMessageContaining("Refresh token generation failed");
        }
    }

    @ParameterizedTest
    @MethodSource("provideInvalidTokens")
    void shouldReturnFalseWhenAccessTokenIsInvalidTest(Exception exception) {
        try (MockedStatic<Jwts> mockedJwts = Mockito.mockStatic(Jwts.class)) {
            mockedJwts.when(Jwts::parser).thenThrow(exception);
            assertThat(jwtProvider.validateAccessToken("invalidToken")).isFalse();
        }
    }

    @ParameterizedTest
    @MethodSource("provideInvalidTokens")
    void shouldReturnFalseWhenRefreshTokenIsInvalidTest(Exception exception) {
        try (MockedStatic<Jwts> mockedJwts = Mockito.mockStatic(Jwts.class)) {
            mockedJwts.when(Jwts::parser).thenThrow(exception);
            assertThat(jwtProvider.validateRefreshToken("invalidToken")).isFalse();
        }
    }

    @ParameterizedTest
    @MethodSource("provideInvalidClaims")
    void shouldThrowExceptionWhenAccessClaimIsInvalidTest(Exception exception, String expectedExceptionMessage) {
        try (MockedStatic<Jwts> mockedJwts = Mockito.mockStatic(Jwts.class)) {
            mockedJwts.when(Jwts::parser).thenThrow(exception);
            assertThatThrownBy(() -> jwtProvider.getAccessClaims("invalidToken"))
                    .isInstanceOf(JwtException.class)
                    .hasMessageContaining(expectedExceptionMessage);
        }
    }

    @ParameterizedTest
    @MethodSource("provideInvalidClaims")
    void shouldThrowExceptionWhenRefreshClaimIsInvalidTest(Exception exception, String expectedExceptionMessage) {
        try (MockedStatic<Jwts> mockedJwts = Mockito.mockStatic(Jwts.class)) {
            mockedJwts.when(Jwts::parser).thenThrow(exception);
            assertThatThrownBy(() -> jwtProvider.getAccessClaims("invalidToken"))
                    .isInstanceOf(JwtException.class)
                    .hasMessageContaining(expectedExceptionMessage);
        }
    }
}

