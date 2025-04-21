package habittracker.authservice.actuator.service;

import habittracker.authservice.actuator.controller.ActuatorController;
import habittracker.authservice.actuator.entity.Metrics;
import habittracker.authservice.actuator.repository.MetricsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MetricsServiceImp implements ActuatorService<Metrics> {
    private static final Logger LOG = LoggerFactory.getLogger(MetricsServiceImp.class);
    private final MetricsRepository metricsRepository;
    private final ActuatorController actuatorController;
    private Clock clock = Clock.systemDefaultZone();

    @Value("${delete.before.seconds}")
    private Long seconds;

    public MetricsServiceImp(MetricsRepository metricsRepository,
                             ActuatorController actuatorController) {
        this.metricsRepository = metricsRepository;
        this.actuatorController = actuatorController;
    }

    public void setClock(Clock clock) {
        this.clock = clock;
    }

    @Override
    @Scheduled(fixedRateString = "${metrics.save.fixed.rate}")
    public void saveInfo() {
        try {
            Metrics metrics = actuatorController.getServiceInfo() != null ? actuatorController.getServiceInfo()
                    .getMetrics() : null;
            LOG.info("Retrieved metrics: {}", metrics);

            if (metrics != null) {
                metricsRepository.save(metrics);
            } else {
                LOG.info("No metrics available to save.");
            }
        } catch (RuntimeException e) {
            LOG.error("Error saving metrics: {}", e.getMessage());
        }
    }

    @Override
    public List<Metrics> getInfo(Long seconds) {
        LocalDateTime timestamp = LocalDateTime.now(clock).minusSeconds(seconds);
        return metricsRepository.findAllWithCreatedAtBefore(timestamp);
    }

    @Override
    @Scheduled(initialDelayString = "${delete.initial.delay}",
               fixedRateString = "${delete.fixed.rate}")
    public void deleteInfo() {
        try {
            List<Metrics> metricsList = getInfo(this.seconds);

            metricsRepository.deleteAll(metricsList);

        } catch (RuntimeException e) {
            // Логирование ошибки, если что-то пошло не так
            LOG.error("Error occurred during the deletion of metrics: {}", e.getMessage());
            // Здесь вы можете выбрать, продолжать ли выполнение или выбрасывать контролируемое исключение
            // Можно выбросить свое собственное исключение, если это необходимо
            // Надо бы добавить эксепшены в микросервис
            // throw new MetricsDeletionException("Failed to delete metrics", e);
        }
    }
}
