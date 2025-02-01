package habittracker.authservice.mainapp.config;

import habittracker.authservice.mainapp.client.FormLoginHttpRequestInterceptor;
import habittracker.authservice.mainapp.client.RestClientUserRestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientBeans {

    @Bean
    public RestClientUserRestClient userRestClient(
            @Value("${user.service.login.uri:http://localhost:8080}") String userServiceUri) {
        return new RestClientUserRestClient(RestClient.builder()
                .baseUrl(userServiceUri)
                .requestInterceptor(
                        new FormLoginHttpRequestInterceptor())
                .build());
    }
}
