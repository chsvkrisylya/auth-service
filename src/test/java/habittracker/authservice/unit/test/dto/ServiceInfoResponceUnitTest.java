package habittracker.authservice.unit.test.dto;

import habittracker.authservice.actuator.dto.ServiceInfoResponse;
import habittracker.authservice.actuator.entity.MainInfo;
import habittracker.authservice.actuator.entity.Metrics;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ServiceInfoResponceUnitTest {

    @Test
    void shouldCreateNoArgsConstructor()  {  //проверяем что создается объект и конструктор без аргументов
        ServiceInfoResponse serviceInfoResponse = new ServiceInfoResponse();
        assertThat(serviceInfoResponse).isNotNull();
        assertThat(serviceInfoResponse.getMainInfo()).isNull();
        assertThat(serviceInfoResponse.getMetrics()).isNull();
    }

    @Test
    void shouldCreateAllArgsConstructor()  {   //проверяем что создается объект и конструктор с аргументами
        MainInfo mainInfo = new MainInfo();
        Metrics metrics = new Metrics();
        ServiceInfoResponse serviceInfoResponse = new ServiceInfoResponse(mainInfo, metrics);
        assertThat(serviceInfoResponse).isNotNull();
        assertThat(serviceInfoResponse.getMainInfo()).isEqualTo(mainInfo);
        assertThat(serviceInfoResponse.getMetrics()).isEqualTo(metrics);
    }

    @Test
    void shouldCreateToString()  {   //проверяем генерацию toString
        ServiceInfoResponse serviceInfoResponse = new ServiceInfoResponse();
        assertThat(serviceInfoResponse.toString()).isNotNull();
        assertThat(serviceInfoResponse.toString()).isEqualTo("ServiceInfoResponse(mainInfo=null, metrics=null)");
    }

    @Test
    void createGetterAndSetter() {  // проверяем генерацию геттеров и сеттеров
        ServiceInfoResponse serviceInfoResponse = new ServiceInfoResponse();
        MainInfo mainInfo = new MainInfo();
        Metrics metrics = new Metrics();
        serviceInfoResponse.setMainInfo(mainInfo);
        serviceInfoResponse.setMetrics(metrics);
        assertThat(serviceInfoResponse.getMainInfo()).isEqualTo(mainInfo);
        assertThat(serviceInfoResponse.getMetrics()).isEqualTo(metrics);
    }
}
