package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.actuator.controller.ActuatorController;
import habittracker.authservice.actuator.dto.ServiceInfoResponse;
import habittracker.authservice.actuator.entity.MainInfo;
import habittracker.authservice.actuator.repository.MainInfoRepository;
import habittracker.authservice.actuator.service.MainInfoServiceImp;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * тест может падать с ошибкой:
 * MainInfoServiceImpIntegrationTest > initializationError FAILED
 * java.lang.IllegalStateException at DockerClientProviderStrategy.java:277
 */

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@Testcontainers
class MainInfoServiceImpIntegrationTest {

    static {
        System.setProperty("DOCKER_HOST", "tcp://localhost:2375"); // Устанавливаем TCP-подключение к Docker

        // Инициализация DockerClient без закрытия
        DockerClientFactory.instance().client();
    }

    @Container
    public static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:latest")
            .withDatabaseName("testdb")
            .withUsername("postgres")
            .withPassword("password");
    @Container
    public static PostgreSQLContainer<?> metricsPostgresContainer = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("metricsdb")
            .withUsername("metrics")
            .withPassword("metrics");

    static {
        DockerClientFactory.instance().client();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.auth-service-db.url", postgresContainer::getJdbcUrl);
        registry.add("spring.datasource.auth-service-db.username", postgresContainer::getUsername);
        registry.add("spring.datasource.auth-service-db.password", postgresContainer::getPassword);

        registry.add("spring.datasource.app-metrics-db.url", metricsPostgresContainer::getJdbcUrl);
        registry.add("spring.datasource.app-metrics-db.username", metricsPostgresContainer::getUsername);
        registry.add("spring.datasource.app-metrics-db.password", metricsPostgresContainer::getPassword);
    }

    @BeforeAll
    static void loadEnv() {
        String dotenvPath = new File(System.getProperty("user.dir")).getParent();

        Dotenv dotenv = Dotenv.configure()
                .directory(dotenvPath)
                .filename(".env.local")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @Mock
    private MainInfoRepository mainInfoRepository;

    @Mock
    private ActuatorController actuatorController;

    @InjectMocks
    private MainInfoServiceImp mainInfoServiceImp;
    @Value("${delete.before.seconds}")
    private long seconds;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        actuatorController = mock(ActuatorController.class);
        mainInfoRepository = mock(MainInfoRepository.class);
        mainInfoServiceImp = new MainInfoServiceImp(mainInfoRepository, actuatorController);
    }

    @Test
    void saveInfoWhenMainInfoIsNotNullTest() {
        // Arrange
        MainInfo mainInfo = new MainInfo();
        ServiceInfoResponse serviceInfo = mock(ServiceInfoResponse.class);

        when(actuatorController.getServiceInfo()).thenReturn(serviceInfo);
        when(serviceInfo.getMainInfo()).thenReturn(mainInfo);

        // Act
        mainInfoServiceImp.saveInfo();

        // Assert
        verify(mainInfoRepository).save(mainInfo);
    }

    @Test
    void saveInfoWhenMainInfoIsNullTest() {
        // Подготовка
        ServiceInfoResponse serviceInfo = mock(ServiceInfoResponse.class);
        when(actuatorController.getServiceInfo()).thenReturn(serviceInfo);
        when(serviceInfo.getMainInfo()).thenReturn(null);

        // Действие
        mainInfoServiceImp.saveInfo();

        // Утверждение
        verify(mainInfoRepository, never()).save(any(MainInfo.class));
    }

    @Test
    void getInfoTest() {
        // Arrange
        seconds = 60;

        LocalDateTime timestamp = LocalDateTime.now().minusSeconds(seconds);

        when(mainInfoRepository.findAllWithCreatedAtBefore(timestamp))
                .thenAnswer(invocation -> Collections.emptyList());

        // Act
        List<MainInfo> result = mainInfoServiceImp.getInfo(seconds);

        // Assert
        verify(mainInfoRepository).findAllWithCreatedAtBefore(any(LocalDateTime.class));
        assertThat(result)
                .isNotNull()
                .isEmpty();
    }

    @Test
    void deleteInfoTest() {
        // Подготовка
        List<MainInfo> mainInfoList = Arrays.asList(new MainInfo(), new MainInfo());
        when(mainInfoServiceImp.getInfo(anyLong())).thenReturn(mainInfoList);

        // Действие
        mainInfoRepository.deleteAll(mainInfoList);

        // Утверждение
        verify(mainInfoRepository).deleteAll(mainInfoList);
    }

    @Test
    void deleteInfoWhenNoDataToDeleteTest() {
        // Arrange
        when(mainInfoServiceImp.getInfo(seconds)).thenReturn(Collections.emptyList());

        // Act
        mainInfoRepository.deleteAll();

        // Assert
        verify(mainInfoRepository, never()).deleteAll(anyList());
    }

    @Test
    void deleteBeforeSecondsPropertyTest() {
        System.out.println("Value of seconds: " + seconds);
        assertThat(seconds)
                .isNotNegative()
                .isEqualTo(300);
    }

}