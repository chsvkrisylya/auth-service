package habittracker.authservice.unit.test.actuator.controller;

import habittracker.authservice.actuator.controller.ActuatorController;
import habittracker.authservice.actuator.dto.ServiceInfoResponse;
import habittracker.authservice.actuator.entity.MainInfo;
import habittracker.authservice.actuator.entity.Metrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ActuatorControllerUnitTest {

    private ActuatorController actuatorController;
    private RestTemplate restTemplateMock;

    @BeforeEach
    void setUp() {
        actuatorController = new ActuatorController();

        restTemplateMock = mock(RestTemplate.class);
        ReflectionTestUtils.setField(actuatorController, "restTemplate", restTemplateMock);
        ReflectionTestUtils.setField(actuatorController, "actuatorUrl", "http://test-service/actuator/info");
    }

    @Test
    void getServiceInfoTest() {
        MainInfo mainInfo = new MainInfo();
        Metrics metrics = new Metrics();
        ServiceInfoResponse mockResponse = new ServiceInfoResponse(mainInfo, metrics);

        ResponseEntity<ServiceInfoResponse> responseEntity = ResponseEntity.ok(mockResponse);
        when(restTemplateMock.getForEntity("http://test-service/actuator/info", ServiceInfoResponse.class))
                .thenReturn(responseEntity);

        ServiceInfoResponse result = actuatorController.getServiceInfo();

        assertNotNull(result);
        assertSame(mainInfo, result.getMainInfo());
        assertSame(metrics, result.getMetrics());
    }
}