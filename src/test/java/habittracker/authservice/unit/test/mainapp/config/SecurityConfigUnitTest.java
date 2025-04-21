package habittracker.authservice.unit.test.mainapp.config;

import habittracker.authservice.mainapp.config.SecurityConfig;
import habittracker.authservice.mainapp.filter.JwtFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.AuthenticationException;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;

@ExtendWith(MockitoExtension.class)
public class SecurityConfigUnitTest {

    @Mock
    private JwtFilter jwtFilter;

    @Mock
    private HttpSecurity httpSecurity;

    @Mock
    private AuthenticationManagerBuilder authManagerBuilder;

    @Mock
    private AuthenticationConfiguration authConfig;

    @InjectMocks
    private SecurityConfig securityConfig;

    @Test
    void shouldCreatePasswordEncoderBean() {
        PasswordEncoder encoder = securityConfig.passwordEncoder();
        assertThat(encoder).isNotNull();
        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);
    }

    @Test
    void shouldCreateDaoAuthenticationProvider() {
        DaoAuthenticationProvider provider = securityConfig.authenticationProvider();
        assertThat(provider).isInstanceOf(DaoAuthenticationProvider.class);
    }

    @Test
    void shouldConfigureAuthenticationManagerBuilder() throws Exception {
        securityConfig.configure(authManagerBuilder);
        verify(authManagerBuilder).eraseCredentials(false);
    }

    @Test
    void shouldCreateAuthenticationManager() throws Exception {
        AuthenticationManager managerMock = mock(AuthenticationManager.class);
        when(authConfig.getAuthenticationManager()).thenReturn(managerMock);

        AuthenticationManager result = securityConfig.authenticationManager(authConfig);
        assertThat(result).isNotNull().isEqualTo(managerMock);
        verify(authConfig).getAuthenticationManager();
    }

    @Test
    void shouldConfigureSecurityFilterChain() throws Exception {
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.formLogin(any())).thenReturn(httpSecurity);
        when(httpSecurity.httpBasic(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.logout(any())).thenReturn(httpSecurity);
        when(httpSecurity.exceptionHandling(any())).thenReturn(httpSecurity);

        SecurityFilterChain mockFilterChain = mock(DefaultSecurityFilterChain.class);
        when(httpSecurity.build()).thenReturn((DefaultSecurityFilterChain) mockFilterChain);

        SecurityFilterChain result = securityConfig.securityFilterChain(httpSecurity);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(mockFilterChain);

        verify(httpSecurity).csrf(any());
        verify(httpSecurity).cors(any());
        verify(httpSecurity).sessionManagement(any());
        verify(httpSecurity).formLogin(any());
        verify(httpSecurity).httpBasic(any());
        verify(httpSecurity).addFilterBefore(eq(jwtFilter), eq(UsernamePasswordAuthenticationFilter.class));
        verify(httpSecurity).authorizeHttpRequests(any());
        verify(httpSecurity).logout(any());
        verify(httpSecurity).exceptionHandling(any());
    }

    @Test
    void shouldNotEraseCredentials() {
        // Act
        securityConfig.configure(authManagerBuilder);

        // Assert
        verify(authManagerBuilder).eraseCredentials(false);
    }

    @Test
    void authenticationEntryPointShouldSendUnauthorizedError() throws IOException {
        SecurityConfig.CommittedResponseAwareEntryPoint entryPoint = new SecurityConfig
                .CommittedResponseAwareEntryPoint();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        AuthenticationException exception = mock(AuthenticationException.class);

        when(response.isCommitted()).thenReturn(false);

        entryPoint.commence(request, response, exception);

        verify(response).sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
    }

    @Test
    void accessDeniedHandlerShouldSendForbiddenError() throws IOException {
        SecurityConfig.CustomAccessDeniedHandler handler = new SecurityConfig.CustomAccessDeniedHandler();
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        AccessDeniedException exception = mock(AccessDeniedException.class);

        when(response.isCommitted()).thenReturn(false);

        handler.handle(request, response, exception);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden");
    }
}