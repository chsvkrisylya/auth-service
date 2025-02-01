package habittracker.authservice.unit.test.mainapp.client;

import habittracker.authservice.mainapp.client.FormLoginHttpRequestInterceptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolderStrategy;

import java.io.IOException;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FormLoginHttpRequestInterceptorUnitTest {

    @Mock
    private SecurityContextHolderStrategy securityContextHolderStrategy;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private ClientHttpRequestExecution execution;

    private FormLoginHttpRequestInterceptor interceptor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        interceptor = new FormLoginHttpRequestInterceptor();
        interceptor.setSecurityContextHolderStrategy(securityContextHolderStrategy);
    }

    @Test
    void interceptTest() throws IOException {
        // Arrange
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        HttpRequest request = factory.createRequest(URI.create("http://localhost:8080/test"), HttpMethod.GET);

        byte[] body = "Request body".getBytes();

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken("username", "password");
        when(securityContext.getAuthentication()).thenReturn(token);
        when(securityContextHolderStrategy.getContext()).thenReturn(securityContext);

        when(execution.execute(any(HttpRequest.class), eq(body))).thenReturn(null);

        // Act
        interceptor.intercept(request, body, execution);

        // Assert
        verify(execution).execute(eq(request), eq(body));
        assertTrue(request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION));
        assertEquals("Basic dXNlcm5hbWU6cGFzc3dvcmQ=", request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
    }
}
