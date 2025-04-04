package habittracker.authservice.unit.test.mainapp.service;


import habittracker.authservice.actuator.controller.ActuatorController;
import habittracker.authservice.actuator.dto.ServiceInfoResponse;
import habittracker.authservice.actuator.entity.Metrics;
import habittracker.authservice.actuator.repository.MetricsRepository;
import habittracker.authservice.actuator.service.MetricsServiceImp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.ZoneId;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class MetricsServiceImpUnitTest {

    private List<Metrics> mockMetricsList;

    @Mock
    private MetricsRepository metricsRepository;

    @Mock
    private ActuatorController actuatorController;

    @InjectMocks
    private MetricsServiceImp metricsServiceImp;

    @BeforeEach
    void setUp() {
        Metrics mockMetric1 = mock(Metrics.class);
        Metrics mockMetric2 = mock(Metrics.class);
        mockMetricsList = List.of(mockMetric1, mockMetric2);
    }

    @Test
    void givenValidMetricsWhenSaveInfoThenMetricsSaved() {
        Metrics mockMetrics = mock(Metrics.class);
        ServiceInfoResponse mockServiceInfoResponse = mock(ServiceInfoResponse.class);
        when(actuatorController.getServiceInfo()).thenReturn(mockServiceInfoResponse);
        when(mockServiceInfoResponse.getMetrics()).thenReturn(mockMetrics);
        metricsServiceImp.saveInfo();

        verify(metricsRepository, times(1)).save(mockMetrics);
    }


    //проверяем ситуацию, когда нет самого объекта ServiceInfoResponse (метод getServiceInfo() возвращает null)
    @Test
    void givenNullServiceInfoWhenSaveInfoThenNoMetricsSaved() {
        when(actuatorController.getServiceInfo()).thenReturn(null);

        metricsServiceImp.saveInfo();

        verify(metricsRepository, never()).save(any());
    }


    // проверяем ситуацию, когда объект ServiceInfoResponse существует,
    // но в нем нет метрик (метод getMetrics() возвращает null).
    @Test
    void givenNullMetricsWhenSaveInfoThenNoMetricsSaved() {
        ServiceInfoResponse mockServiceInfoResponse = mock(ServiceInfoResponse.class);

        when(actuatorController.getServiceInfo()).thenReturn(mockServiceInfoResponse);

        when(mockServiceInfoResponse.getMetrics()).thenReturn(null);

        metricsServiceImp.saveInfo();

        verify(metricsRepository, never()).save(any());
    }

    // тест на Корректное возвращение метрик из репозитория
    @Test
    void givenTimeIntervalWhenGetInfoThenMetricsReturned() {

        when(metricsRepository.findAllWithCreatedAtBefore(any(LocalDateTime.class))).thenReturn(mockMetricsList);
        List<Metrics> result = metricsServiceImp.getInfo(3600L);

        verify(metricsRepository, times(1)).findAllWithCreatedAtBefore(any(LocalDateTime.class));
        assertThat(result).hasSize(2);
    }

    //Проверка корректности вычисленного времени
    @Test
    void givenTimeIntervalWhenGetInfoThenCorrectTimestampUsed() {
        Clock fixedClock = Clock.fixed(Instant.parse("2025-02-07T12:00:00Z"), ZoneId.systemDefault());
        metricsServiceImp.setClock(fixedClock);
        when(metricsRepository.findAllWithCreatedAtBefore(any())).thenReturn(mockMetricsList);

        metricsServiceImp.getInfo(3600L);

        ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(metricsRepository).findAllWithCreatedAtBefore(captor.capture());

        LocalDateTime actualTimestamp = captor.getValue();

        LocalDateTime expectedTimestamp = LocalDateTime.now(fixedClock).minusSeconds(3600);

        assertThat(expectedTimestamp).isEqualTo(actualTimestamp);
    }

    /**
     * Убрать использование ReflectionTestUtils,
     * если появится возможность передавать seconds через конструктор.
     */
    @Test
    void givenMetricsOlderThanThresholdWhenDeleteInfoThenMetricsDeleted() {
        ReflectionTestUtils.setField(metricsServiceImp, "seconds", 300L);

        when(metricsRepository.findAllWithCreatedAtBefore(any(LocalDateTime.class)))
                .thenReturn(mockMetricsList);

        metricsServiceImp.deleteInfo();

        verify(metricsRepository, times(1)).deleteAll(mockMetricsList);

    }

}