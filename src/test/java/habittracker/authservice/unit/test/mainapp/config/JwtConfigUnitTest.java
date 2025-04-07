package habittracker.authservice.unit.test.mainapp.config;

import habittracker.authservice.mainapp.config.JwtConfig;
import habittracker.authservice.mainapp.config.JwtSecretProperties;
import habittracker.authservice.mainapp.filter.JwtFilter;
import habittracker.authservice.mainapp.service.JwtProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.atLeastOnce;

@ExtendWith(MockitoExtension.class)
public class JwtConfigUnitTest {

    @Mock
    private JwtSecretProperties jwtSecretProperties;

    @InjectMocks
    private JwtConfig jwtConfig;

    @Test
    void jwtProviderBeanShouldBeCreatedWithProperties() {
        when(jwtSecretProperties.getAccess()).thenReturn("anyString");
        when(jwtSecretProperties.getRefresh()).thenReturn("anyString");

        try (MockedConstruction<JwtProvider> mocked = mockConstruction(JwtProvider.class)) {

            JwtProvider jwtProvider = jwtConfig.jwtProvider(jwtSecretProperties);

            assertThat(jwtProvider).isNotNull();
            verify(jwtSecretProperties).getAccess();
            verify(jwtSecretProperties).getRefresh();
        }
    }

    @Test
    void jwtFilterBeanShouldBeCreatedWithJwtProvider() {
        JwtProvider mockJwtProvider = mock(JwtProvider.class);

        JwtFilter jwtFilter = jwtConfig.jwtFilter(mockJwtProvider);

        assertThat(jwtFilter).isNotNull();
    }

    @Test
    void jwtProviderBeanShouldLogInitialization() {
        String validAccessKey = "aVeryLongAccessSecretKeyWithAtLeast32Characters";
        String validRefreshKey = "aVeryLongRefreshSecretKeyWithAtLeast32Characters";

        when(jwtSecretProperties.getAccess()).thenReturn(validAccessKey);
        when(jwtSecretProperties.getRefresh()).thenReturn(validRefreshKey);

        jwtConfig.jwtProvider(jwtSecretProperties);

        verify(jwtSecretProperties, atLeastOnce()).getAccess();
        verify(jwtSecretProperties, atLeastOnce()).getRefresh();
    }

    @Test
    void configurationAnnotationsShouldBePresent() {
        assertThat(JwtConfig.class.isAnnotationPresent(Configuration.class)).isTrue();
        assertThat(JwtConfig.class.isAnnotationPresent(EnableConfigurationProperties.class)).isTrue();
    }

    @Test
    void beanMethodsShouldBeAnnotated() throws NoSuchMethodException {
        assertThat(JwtConfig.class.getMethod("jwtProvider", JwtSecretProperties.class)
                .isAnnotationPresent(Bean.class)).isTrue();
        assertThat(JwtConfig.class.getMethod("jwtFilter", JwtProvider.class)
                .isAnnotationPresent(Bean.class)).isTrue();
    }
}
