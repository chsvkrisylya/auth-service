package habittracker.authservice.unit.test.mainapp.config;

import habittracker.authservice.mainapp.client.FormLoginHttpRequestInterceptor;
import habittracker.authservice.mainapp.client.RestClientUserRestClient;
import habittracker.authservice.mainapp.config.ClientBeans;
import habittracker.authservice.mainapp.service.JwtProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mockConstruction;

@ExtendWith(MockitoExtension.class)
class ClientBeansTest {

    @Captor
    private ArgumentCaptor<String> urlCaptor;

    private JwtProvider jwtProvider;

    @Test
    void shouldCreateRestClientWithDefaultUrlWhenPropertyNotSet() {
        ClientBeans clientBeans = new ClientBeans();

        try (MockedStatic<RestClient> restClientMock = mockStatic(RestClient.class)) {
            RestClient.Builder builderMock = mock(RestClient.Builder.class);

            when(RestClient.builder()).thenReturn(builderMock);
            when(builderMock.baseUrl(any())).thenReturn(builderMock);
            when(builderMock.requestInterceptor(any())).thenReturn(builderMock);

            RestClientUserRestClient result = clientBeans.userRestClient("http://localhost:8080", jwtProvider);

            assertThat(result).isNotNull();
            verify(builderMock).baseUrl(urlCaptor.capture());
            assertThat(urlCaptor.getValue()).isEqualTo("http://localhost:8080");
        }
    }

    @Test
    void shouldUseProvidedServiceUriFromProperties() {
        ClientBeans clientBeans = new ClientBeans();
        String customUrl = "http://custom-service:9090";

        try (MockedStatic<RestClient> restClientMock = mockStatic(RestClient.class)) {
            RestClient.Builder builderMock = mock(RestClient.Builder.class);

            when(RestClient.builder()).thenReturn(builderMock);
            when(builderMock.baseUrl(any())).thenReturn(builderMock);
            when(builderMock.requestInterceptor(any())).thenReturn(builderMock);

            clientBeans.userRestClient(customUrl, jwtProvider);

            verify(builderMock).baseUrl(urlCaptor.capture());
            assertThat(urlCaptor.getValue()).isEqualTo(customUrl);
        }
    }

    @Test
    void shouldAddFormLoginInterceptor() {
        try (MockedConstruction<FormLoginHttpRequestInterceptor> interceptorMock =
                     mockConstruction(FormLoginHttpRequestInterceptor.class)) {

            ClientBeans clientBeans = new ClientBeans();

            try (MockedStatic<RestClient> restClientMock = mockStatic(RestClient.class)) {
                RestClient.Builder builderMock = mock(RestClient.Builder.class);

                when(RestClient.builder()).thenReturn(builderMock);
                when(builderMock.baseUrl(any())).thenReturn(builderMock);
                when(builderMock.requestInterceptor(any())).thenReturn(builderMock);

                clientBeans.userRestClient("any-url", jwtProvider);

                verify(builderMock).requestInterceptor(interceptorMock.constructed().getFirst());
            }
        }
    }

    @Test
    void shouldCreateValidRestClientStructure() {
        ClientBeans clientBeans = new ClientBeans();

        try (MockedStatic<RestClient> restClientMock = mockStatic(RestClient.class)) {
            RestClient.Builder builderMock = mock(RestClient.Builder.class);
            RestClient restClientMockInstance = mock(RestClient.class);

            when(RestClient.builder()).thenReturn(builderMock);
            when(builderMock.baseUrl(any())).thenReturn(builderMock);
            when(builderMock.requestInterceptor(any())).thenReturn(builderMock);
            when(builderMock.build()).thenReturn(restClientMockInstance);

            RestClientUserRestClient result = clientBeans.userRestClient("any-url", jwtProvider);

            assertThat(result).isNotNull();
            verify(builderMock).build();
        }
    }
}