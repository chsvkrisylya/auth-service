package habittracker.authservice;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jdbc.repository.config.EnableJdbcAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "habittracker.authservice")
@EnableScheduling
@EnableJdbcAuditing
@ComponentScan(basePackages = {
        "habittracker.authservice.mainapp"
})
@EnableFeignClients
public class AuthServiceApplication {

    private static final Logger LOG = LoggerFactory.getLogger(AuthServiceApplication.class);

    public static void main(String[] args) {
        // Загружаем .env перед инициализацией Spring
        loadEnvVariables();

        SpringApplication app = new SpringApplication(AuthServiceApplication.class);
        app.setAdditionalProfiles("dev"); // Установим нужный профиль
        app.run(args);
    }

    private static void loadEnvVariables() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .filename(".env.local")
                    .ignoreIfMissing()
                    .load();

            dotenv.entries().forEach(entry -> {
                System.setProperty(entry.getKey(), entry.getValue());
                LOG.info("Loaded env var: {}", entry.getKey());
            });
        } catch (Exception e) {
            LOG.warn("Failed to load .env.local file", e);
        }
    }
}
