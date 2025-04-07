package habittracker.authservice.unit.test.util;

import habittracker.authservice.mainapp.entity.JwtAuthentication;
import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.util.JwtUtils;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class JwtUtilsUnitTest {
    @Mock
    private Claims claims;

    @Test
    void generateShouldCreateJwtAuthenticationWithUsername() {
        String expectedUsername = "testUser";
        when(claims.getSubject()).thenReturn(expectedUsername);
        when(claims.get("roles", List.class)).thenReturn(List.of("ROLE_USER"));

        JwtAuthentication result = JwtUtils.generate(claims);

        assertThat(result.getUsername()).isEqualTo(expectedUsername);
    }

    @Test
    void generateShouldCreateJwtAuthenticationWithRoles() {
        Role userRole = new Role(1L, "ROLE_USER");
        Role adminRole = new Role(2L, "ROLE_ADMIN");
        List<String> roleNames = List.of(userRole.getName(), adminRole.getName());

        when(claims.getSubject()).thenReturn("testUser");
        when(claims.get("roles", List.class)).thenReturn(roleNames);

        JwtAuthentication result = JwtUtils.generate(claims);

        assertThat(result.getRoles())
                .hasSize(2)
                .extracting(Role::getName)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER");
    }

    @Test
    void generateShouldHandleEmptyRoles() {
        when(claims.getSubject()).thenReturn("testUser");
        when(claims.get("roles", List.class)).thenReturn(List.of());

        JwtAuthentication result = JwtUtils.generate(claims);

        assertThat(result.getRoles()).isEmpty();
    }

    @Test
    void generateShouldHandleNullRoles() {
        when(claims.getSubject()).thenReturn("testUser");

        when(claims.get("roles", List.class)).thenReturn(Collections.emptyList());

        JwtAuthentication result = JwtUtils.generate(claims);

        assertThat(result.getRoles()).isEmpty();
    }
}
