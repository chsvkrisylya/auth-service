package habittracker.authservice.mainapp.config;

import habittracker.authservice.mainapp.client.FormLoginHttpRequestInterceptor;
import habittracker.authservice.mainapp.client.RestClientUserRestClient;
import habittracker.authservice.mainapp.service.JwtProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientBeans {

    @Bean
    public RestClientUserRestClient userRestClient(
            @Value("${user.service.base-url:http://localhost:57870}") String userServiceBaseUrl,
            JwtProvider jwtProvider) {

        return new RestClientUserRestClient(
                RestClient.builder()
                        .baseUrl(userServiceBaseUrl)
                        .requestInterceptor(new FormLoginHttpRequestInterceptor(jwtProvider))
                        .build(),
                jwtProvider
        );
    }
}
