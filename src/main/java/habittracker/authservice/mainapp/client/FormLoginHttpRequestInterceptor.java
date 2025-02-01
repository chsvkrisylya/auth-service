package habittracker.authservice.mainapp.client;

import lombok.Setter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;

import java.io.IOException;
import java.nio.charset.Charset;

@Setter
public class FormLoginHttpRequestInterceptor implements ClientHttpRequestInterceptor {

    private SecurityContextHolderStrategy securityContextHolderStrategy
            = SecurityContextHolder.getContextHolderStrategy();

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            Authentication authentication = securityContextHolderStrategy.getContext().getAuthentication();
            String encodedCredentials = HttpHeaders.encodeBasicAuth(authentication.getName(),
                    (String) authentication.getCredentials(), Charset.defaultCharset());
            HttpHeaders headers = request.getHeaders();
            if (!headers.containsKey("Authorization")) {
                headers.setBasicAuth(encodedCredentials);
            }
        }
        return execution.execute(request, body);
    }
}
