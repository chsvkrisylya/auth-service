package habittracker.authservice.unit.test.mainapp.config;

import habittracker.authservice.mainapp.config.SecurityConfig;
import habittracker.authservice.mainapp.filter.JwtFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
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
    void shouldConfigureAuthenticationManagerBuilder() throws Exception {
        securityConfig.configure(authManagerBuilder);
        verify(authManagerBuilder).eraseCredentials(false);
    }

    @Test
    void shouldCreateAuthenticationManager() throws Exception {
        when(authConfig.getAuthenticationManager()).thenReturn(mock(AuthenticationManager.class));

        AuthenticationManager manager = securityConfig.authenticationManager(authConfig);
        assertThat(manager).isNotNull();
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
        verify(httpSecurity).addFilterBefore(eq(jwtFilter), eq(UsernamePasswordAuthenticationFilter.class));
        verify(httpSecurity).authorizeHttpRequests(any());
        verify(httpSecurity).logout(any());
        verify(httpSecurity).exceptionHandling(any());
    }

    @Test
    void shouldNotEraseCredentials() throws Exception {
        securityConfig.configure(authManagerBuilder);
        verify(authManagerBuilder).eraseCredentials(false);
    }
}
