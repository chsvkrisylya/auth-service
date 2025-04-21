package habittracker.authservice.mainapp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt.secret")
@Data
public class JwtSecretProperties {
    private String access;
    private String refresh;
}
