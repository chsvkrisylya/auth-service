package habittracker.authservice.integration;

import habittracker.authservice.AuthServiceApplication;
import habittracker.authservice.actuator.controller.ActuatorController;
import habittracker.authservice.actuator.dto.ServiceInfoResponse;
import habittracker.authservice.actuator.entity.Metrics;
import habittracker.authservice.actuator.repository.MetricsRepository;
import habittracker.authservice.actuator.service.MetricsServiceImp;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = AuthServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@Testcontainers
class MetricsServiceImpIntegrationTest {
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
                .filename(".env.dev")
                .load();

        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
    }

    @InjectMocks
    private MetricsServiceImp metricsService;

    @Mock
    private MetricsRepository metricsRepository;

    @Mock
    private ActuatorController actuatorController;

    @Value("${delete.before.seconds}")
    private Long seconds;

    @Test
    void saveInfoSuccessTest() {

        Metrics mockMetrics = new Metrics();
        mockMetrics.setId(1L);

        ServiceInfoResponse mockServiceInfoResponse = new ServiceInfoResponse();
        mockServiceInfoResponse.setMetrics(mockMetrics);

        when(actuatorController.getServiceInfo()).thenReturn(mockServiceInfoResponse);

        metricsService.saveInfo();

        verify(metricsRepository, times(1)).save(mockMetrics);
    }

    @Test
    void saveInfoNoMetricsTest() {

        ServiceInfoResponse mockServiceInfoResponse = new ServiceInfoResponse();

        mockServiceInfoResponse.setMetrics(null);

        when(actuatorController.getServiceInfo()).thenReturn(mockServiceInfoResponse);

        metricsService.saveInfo();

        verify(metricsRepository, never()).save(any());
    }

    @Test
    void saveInfoSaveThrowsExceptionTest() {
        Metrics mockMetrics = new Metrics();
        ServiceInfoResponse mockServiceInfoResponse = new ServiceInfoResponse();
        mockServiceInfoResponse.setMetrics(mockMetrics);

        when(actuatorController.getServiceInfo()).thenReturn(mockServiceInfoResponse);
        doThrow(new RuntimeException("DB save error")).when(metricsRepository).save(any());

        assertDoesNotThrow(() -> metricsService.saveInfo());
    }

    @Test
    void saveInfoMultipleSuccessTest() {
        Metrics mockMetrics = new Metrics();
        ServiceInfoResponse mockServiceInfoResponse = new ServiceInfoResponse();
        mockServiceInfoResponse.setMetrics(mockMetrics);

        when(actuatorController.getServiceInfo()).thenReturn(mockServiceInfoResponse);

        for (int i = 0; i < 5; i++) {
            metricsService.saveInfo();
        }

        verify(metricsRepository, times(5)).save(mockMetrics);
    }

    @Test
    void testRepositoryTest() {
        seconds = 60L;
        LocalDateTime timestamp = LocalDateTime.now().minusSeconds(seconds);

        Metrics metric1 = new Metrics();
        metric1.setCreatedAt(LocalDateTime.now().minusMinutes(2));

        Metrics metric2 = new Metrics();
        metric2.setCreatedAt(LocalDateTime.now().minusMinutes(3));

        when(metricsRepository.findAllWithCreatedAtBefore(timestamp)).thenReturn(Arrays.asList(metric1, metric2));

        List<Metrics> metrics = metricsRepository.findAllWithCreatedAtBefore(timestamp);

        assertEquals(2, metrics.size());
    }

    @Test
    void getInfoNoMetricsTest() {
        seconds = 60L;
        LocalDateTime timestamp = LocalDateTime.now().minusSeconds(seconds);

        when(metricsRepository.findAllWithCreatedAtBefore(timestamp)).thenReturn(Collections.emptyList());

        List<Metrics> result = metricsService.getInfo(seconds);

        assertEquals(0, result.size());
    }

    @Test
    void getInfoZeroSecondsTest() {
        seconds = 0L;
        LocalDateTime timestamp = LocalDateTime.now().minusSeconds(seconds);

        when(metricsRepository.findAllWithCreatedAtBefore(timestamp)).thenReturn(Collections.emptyList());

        List<Metrics> result = metricsService.getInfo(seconds);

        assertEquals(0, result.size());
    }

    @Test
    void testRepositoryWithExceptionTest() {
        LocalDateTime timestamp = LocalDateTime.now().minusSeconds(60L);
        when(metricsRepository.findAllWithCreatedAtBefore(timestamp)).thenThrow(new RuntimeException("Database error"));

        Exception exception = assertThrows(RuntimeException.class, () ->
                metricsRepository.findAllWithCreatedAtBefore(timestamp));

        assertEquals("Database error", exception.getMessage());
    }

    @Test
    void deleteInfoWithMetricsTest() {
        LocalDateTime now = LocalDateTime.now();

        Metrics metric1 = new Metrics();

        metric1.setCreatedAt(now.minusSeconds(30));

        Metrics metric2 = new Metrics();

        metric2.setCreatedAt(now.minusSeconds(20));

        List<Metrics> metricsList = Arrays.asList(metric1, metric2);

        long secondsValue = 60;

        ReflectionTestUtils.setField(metricsService, "seconds", secondsValue);

        when(metricsRepository.findAllWithCreatedAtBefore(any())).thenReturn(metricsList);

        metricsService.deleteInfo();

    }

    @Test
    void deleteInfoNoMetricsTest() {

        when(metricsService.getInfo(seconds)).thenReturn(Collections.emptyList());

        long secondsValue = 60;

        ReflectionTestUtils.setField(metricsService, "seconds", secondsValue);

        metricsService.deleteInfo();

        verify(metricsRepository).deleteAll(any());

        verify(metricsRepository).findAllWithCreatedAtBefore(any());

        verify(metricsRepository).deleteAll(any());

    }

    @Test
    void deleteInfoWithErrorTest() {

        when(metricsRepository.findAllWithCreatedAtBefore(any())).thenThrow(new RuntimeException("Database error"));

        long secondsValue = 60;

        ReflectionTestUtils.setField(metricsService, "seconds", secondsValue);

        assertDoesNotThrow(() -> metricsService.deleteInfo());

        verify(metricsRepository, times(1)).findAllWithCreatedAtBefore(any());

        verifyNoMoreInteractions(metricsRepository);
    }

    @Test
    void testDeleteBeforeSecondsPropertyTest() {
        assertNotNull(seconds);
        assertTrue(seconds > 0);
    }
}
