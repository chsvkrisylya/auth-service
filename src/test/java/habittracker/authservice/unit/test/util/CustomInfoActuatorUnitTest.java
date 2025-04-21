package habittracker.authservice.unit.test.util;

import habittracker.authservice.actuator.service.util.CustomInfoActuator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.metrics.MetricsEndpoint;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.info.GitProperties;
import org.springframework.core.env.Environment;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomInfoActuatorUnitTest {

    private CustomInfoActuator customInfoActuator;

    @Mock
    private Environment environment;

    @Mock
    private BuildProperties buildProperties;

    @Mock
    private MetricsEndpoint metricsEndpoint;

    @Mock
    private GitProperties gitProperties;

    @Mock
    private MetricsEndpoint.Sample uptimeSample;

    @Mock
    private MetricsEndpoint.Sample cpuUsageSample;

    @Mock
    private MetricsEndpoint.Sample memoryUsageSample;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        when(buildProperties.getName()).thenReturn("testApp");
        when(buildProperties.getArtifact()).thenReturn("testArtifact");
        when(buildProperties.getTime()).thenReturn(Instant.now());
        when(buildProperties.getVersion()).thenReturn("1.0.0");

        when(environment.getProperty("server.servlet.context-path", "/")).thenReturn("/");
        when(environment.getActiveProfiles()).thenReturn(new String[]{"dev"});

        when(uptimeSample.getValue()).thenReturn(12345.0);
        when(cpuUsageSample.getValue()).thenReturn(10.0);
        when(memoryUsageSample.getValue()).thenReturn(256.0);

        MetricsEndpoint.MetricDescriptor uptimeMetricDescriptor = createMetricDescriptor(uptimeSample);
        MetricsEndpoint.MetricDescriptor cpuUsageMetricDescriptor = createMetricDescriptor(cpuUsageSample);
        MetricsEndpoint.MetricDescriptor memoryUsageMetricDescriptor = createMetricDescriptor(memoryUsageSample);

        when(metricsEndpoint.metric("process.uptime", null)).thenReturn(uptimeMetricDescriptor);
        when(metricsEndpoint.metric("process.cpu.usage", null)).thenReturn(cpuUsageMetricDescriptor);
        when(metricsEndpoint.metric("jvm.memory.used", null)).thenReturn(memoryUsageMetricDescriptor);

        when(gitProperties.getBranch()).thenReturn("main");
        when(gitProperties.getCommitId()).thenReturn("abcdef123");

        customInfoActuator = new CustomInfoActuator(environment, buildProperties, metricsEndpoint, gitProperties);
    }

    private MetricsEndpoint.MetricDescriptor createMetricDescriptor(MetricsEndpoint.Sample sample) {

        MetricsEndpoint.MetricDescriptor metricDescriptor = mock(MetricsEndpoint.MetricDescriptor.class);

        when(metricDescriptor.getMeasurements()).thenReturn(Collections.singletonList(sample));
        return metricDescriptor;
    }

    @Test
    void contributeTest() {

        Info.Builder builder = new Info.Builder();

        customInfoActuator.contribute(builder);

        Map<String, Object> details = builder.build().getDetails();

        @SuppressWarnings("unchecked")
        Map<String, Object> mainInfo = (Map<String, Object>) details.get("mainInfo");
        assertThat(mainInfo)
                .containsEntry("applicationName", "testApp")
                .containsEntry("artifactId", "testArtifact")
                .containsEntry("appVersion", "1.0.0")
                .containsEntry("contextPath", "/");
        assertThat(mainInfo.get("launchTime")).isNotNull(); // Проверяем, что время запуска не null
        assertThat((String[]) mainInfo.get("activeProfiles")).isEqualTo(new String[]{"dev"});

        @SuppressWarnings("unchecked")
        Map<String, Object> metrics = (Map<String, Object>) details.get("metrics");
        assertThat(metrics)
                .containsEntry("uptime", 12345.0)
                .containsEntry("cpuUsage", 10.0)
                .containsEntry("memoryUsage", 256.0)
                .containsEntry("currentBranch", "main")
                .containsEntry("lastCommit", "abcdef123");
    }
}