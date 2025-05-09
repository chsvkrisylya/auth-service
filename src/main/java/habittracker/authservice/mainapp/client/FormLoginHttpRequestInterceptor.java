package habittracker.authservice.mainapp.client;

import habittracker.authservice.mainapp.service.JwtProvider;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.util.List;

@Setter
@Slf4j
public class FormLoginHttpRequestInterceptor implements ClientHttpRequestInterceptor {

    private final JwtProvider jwtProvider;

    //TODO Проверить другие публичные эндпоинты, если не пропускает интерсептор - добавить в коллецию
    private List<String> publicEndpoints = List.of("/user-api/user/forgot-password", "/api/auth/forgot-password");

    public FormLoginHttpRequestInterceptor(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {

        boolean isPublicEndpoint = publicEndpoints.stream()
                .anyMatch(endpoint -> request.getURI().getPath().contains(endpoint));

        if (!isPublicEndpoint) {
            String token = jwtProvider.getCurrentToken();
            if (token != null && !token.isBlank()) {
                request.getHeaders().set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            } else {
                throw new IllegalStateException("No JWT token available for secured endpoint: "
                        + request.getURI().getPath());
            }
        }
        // Добавляем обязательные заголовки
        if (!request.getHeaders().containsKey(HttpHeaders.CONTENT_TYPE)) {
            request.getHeaders().set(HttpHeaders.CONTENT_TYPE, "application/json");
        }

        log.debug("Intercepted request to {} with headers: {}",
                request.getURI(), request.getHeaders());
        return execution.execute(request, body);
    }
}
