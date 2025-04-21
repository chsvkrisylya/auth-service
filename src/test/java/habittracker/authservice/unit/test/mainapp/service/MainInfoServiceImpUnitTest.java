package habittracker.authservice.unit.test.mainapp.service;

import habittracker.authservice.actuator.controller.ActuatorController;
import habittracker.authservice.actuator.dto.ServiceInfoResponse;
import habittracker.authservice.actuator.entity.MainInfo;
import habittracker.authservice.actuator.repository.MainInfoRepository;
import habittracker.authservice.actuator.service.MainInfoServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.anyList;

@ExtendWith(MockitoExtension.class)
class MainInfoServiceImpUnitTest {

    @Mock
    private MainInfoRepository mainInfoRepository;

    @Mock
    private ActuatorController actuatorController;

    @InjectMocks
    private MainInfoServiceImp mainInfoService;

    private final Long seconds = 3600L;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mainInfoService = new MainInfoServiceImp(mainInfoRepository, actuatorController);
        ReflectionTestUtils.setField(mainInfoService, "seconds", seconds);
    }

    @Test
    void givenValidMainInfoWhenSaveInfoThenRepositorySavesMainInfoOnlyOneTime() {
        // Given
        MainInfo mainInfo = new MainInfo();
        mainInfo.setApplicationName("test-app");
        mainInfo.setCreatedAt(LocalDateTime.now());
        ServiceInfoResponse serviceInfo = mock(ServiceInfoResponse.class);
        when(actuatorController.getServiceInfo()).thenReturn(serviceInfo);
        when(serviceInfo.getMainInfo()).thenReturn(mainInfo);

        // When
        mainInfoService.saveInfo();

        // Then
        verify(mainInfoRepository, times(1)).save(mainInfo);
    }

    @Test
    void givenNullMainInfoWhenSaveInfoThenRepositoryDoesNotSave() {
        // Given
        ServiceInfoResponse serviceInfo = mock(ServiceInfoResponse.class);
        when(actuatorController.getServiceInfo()).thenReturn(serviceInfo);
        when(serviceInfo.getMainInfo()).thenReturn(null);

        // When
        mainInfoService.saveInfo();

        // Then
        verify(mainInfoRepository, never()).save(any(MainInfo.class));
    }

    @Test
    void givenTimestampWhenGetInfoThenReturnListOfMainInfoBeforeTimestamp() {
        // Given
        MainInfo oldInfo = new MainInfo();
        oldInfo.setCreatedAt(LocalDateTime.now().minusSeconds(seconds).minusSeconds(10));
        List<MainInfo> expectedList = Collections.singletonList(oldInfo);
        when(mainInfoRepository.findAllWithCreatedAtBefore(any(LocalDateTime.class))).thenReturn(expectedList);

        // When
        List<MainInfo> result = mainInfoService.getInfo(seconds);

        // Then
        assertThat(result).isEqualTo(expectedList);
        verify(mainInfoRepository, times(1)).findAllWithCreatedAtBefore(any(LocalDateTime.class));
    }

    @Test
    void givenOldRecordsWhenDeleteInfoThenRepositoryDeletesOldRecords() {
        // Given
        MainInfo oldInfo = new MainInfo();
        oldInfo.setId(1L);
        oldInfo.setCreatedAt(LocalDateTime.now().minusSeconds(seconds).minusSeconds(10));
        List<MainInfo> oldRecords = Collections.singletonList(oldInfo);
        when(mainInfoRepository.findAllWithCreatedAtBefore(any(LocalDateTime.class))).thenReturn(oldRecords);

        // When
        mainInfoService.deleteInfo();

        // Then
        verify(mainInfoRepository, times(1)).findAllWithCreatedAtBefore(any(LocalDateTime.class));
        verify(mainInfoRepository, times(1)).deleteAll(oldRecords);
    }

    @Test
    void givenNoOldRecordsWhenDeleteInfoThenRepositoryDoesNotDelete() {
        // Given
        when(mainInfoRepository.findAllWithCreatedAtBefore(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        // When
        mainInfoService.deleteInfo();

        // Then
        verify(mainInfoRepository, times(1))
                .findAllWithCreatedAtBefore(any(LocalDateTime.class));
        verify(mainInfoRepository, never()).deleteAll(anyList());
    }
}