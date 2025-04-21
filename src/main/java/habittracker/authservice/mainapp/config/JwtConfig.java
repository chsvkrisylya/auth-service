package habittracker.authservice.mainapp.config;

import habittracker.authservice.mainapp.filter.JwtFilter;
import habittracker.authservice.mainapp.service.JwtProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties(JwtSecretProperties.class)
public class JwtConfig {

    @Bean
    public JwtProvider jwtProvider(JwtSecretProperties jwtSecretProperties) {
        log.info("Initializing JwtProvider with access: {}, refresh: {}",
                jwtSecretProperties.getAccess() != null ? "set" : "not set",
                jwtSecretProperties.getRefresh() != null ? "set" : "not set");
        return new JwtProvider(jwtSecretProperties);
    }

    @Bean
    public JwtFilter jwtFilter(JwtProvider jwtProvider) {
        log.info("Creating JwtFilter with provider: {}", jwtProvider.getClass().getSimpleName());
        return new JwtFilter(jwtProvider);
    }
}
