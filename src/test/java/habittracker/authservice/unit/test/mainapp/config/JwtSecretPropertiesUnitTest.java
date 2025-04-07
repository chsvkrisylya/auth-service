package habittracker.authservice.unit.test.mainapp.config;

import habittracker.authservice.mainapp.config.JwtSecretProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = JwtSecretProperties.class)
@EnableConfigurationProperties
@TestPropertySource(properties = {
        "jwt.secret.access=testAccessKey123456789012345678901234",
        "jwt.secret.refresh=testRefreshKey12345678901234567890123"
})
public class JwtSecretPropertiesUnitTest {

    @Test
    void shouldLoadPropertiesCorrectly(@Autowired JwtSecretProperties properties) {
        assertThat(properties.getAccess()).isEqualTo("testAccessKey123456789012345678901234");
        assertThat(properties.getRefresh()).isEqualTo("testRefreshKey12345678901234567890123");
    }

    @Test
    void shouldHaveWorkingLombokAnnotations() {
        JwtSecretProperties properties = new JwtSecretProperties();
        properties.setAccess("access123");
        properties.setRefresh("refresh123");

        assertThat(properties.getAccess()).isEqualTo("access123");
        assertThat(properties.getRefresh()).isEqualTo("refresh123");

        assertThat(properties.toString()).isNotNull();
        assertThat(properties).isEqualTo(properties);
        assertThat(new JwtSecretProperties()).isNotEqualTo(properties);
    }

    @Test
    void shouldHandleNullValues() {
        JwtSecretProperties properties = new JwtSecretProperties();

        assertThat(properties.getAccess()).isNull();
        assertThat(properties.getRefresh()).isNull();

        properties.setAccess(null);
        properties.setRefresh(null);

        assertThat(properties.getAccess()).isNull();
        assertThat(properties.getRefresh()).isNull();
    }

    @Test
    void shouldLoadFromYmlFile(@Autowired JwtSecretProperties properties) {
        assertThat(properties.getAccess()).isNotNull();
        assertThat(properties.getRefresh()).isNotNull();
        assertThat(properties.getAccess().length() >= 32).isTrue();
        assertThat(properties.getRefresh().length() >= 32).isTrue();
    }

}
