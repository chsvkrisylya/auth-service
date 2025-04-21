package habittracker.authservice.unit.test.mainapp.filter;

import habittracker.authservice.mainapp.entity.JwtAuthentication;
import habittracker.authservice.mainapp.entity.Role;
import habittracker.authservice.mainapp.filter.JwtFilter;
import habittracker.authservice.mainapp.service.JwtProvider;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class JwtFilterUnitTest {
    @Mock
    private JwtProvider jwtProvider;
    @Mock
    private FilterChain filterChain;

    private JwtFilter jwtFilter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        jwtFilter = new JwtFilter(jwtProvider);
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        SecurityContextHolder.clearContext();
    }

    private String getTokenFromRequest(HttpServletRequest request) throws Exception {
        Method method = JwtFilter.class.getDeclaredMethod("getTokenFromRequest", HttpServletRequest.class);
        method.setAccessible(true);
        return (String) method.invoke(jwtFilter, request);
    }

    @Test
    void getTokenFromRequestShouldExtractToken() throws Exception {
        request.addHeader("Authorization", "Bearer test.token");
        String token = getTokenFromRequest(request);
        assertThat(token).isEqualTo("test.token");
    }

    @Test
    void doFilterInternalShouldProcessValidToken() throws Exception {
        request.addHeader("Authorization", "Bearer valid.token");

        Role userRole = new Role(1L, "ROLE_USER");
        Role adminRole = new Role(2L, "ROLE_ADMIN");
        List<String> roleNames = List.of(userRole.getName(), adminRole.getName());

        Claims mockClaims = mock(Claims.class);
        when(mockClaims.getSubject()).thenReturn("testUser");
        when(mockClaims.get("roles", List.class)).thenReturn(List.of("ROLE_USER")); // Добавляем роли

        when(jwtProvider.validateAccessToken("valid.token")).thenReturn(true);
        when(jwtProvider.getAccessClaims("valid.token")).thenReturn(mockClaims);

        Method method = JwtFilter.class.getDeclaredMethod("doFilterInternal",
                HttpServletRequest.class, HttpServletResponse.class, FilterChain.class);
        method.setAccessible(true);
        method.invoke(jwtFilter, request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isNotNull()
                .isInstanceOf(JwtAuthentication.class)
                .hasFieldOrPropertyWithValue("authenticated", true);

        JwtAuthentication auth = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        assertThat(auth.getRoles())
                .hasSize(1)
                .extracting(Role::getName)
                .containsExactly("ROLE_USER");
    }
}
