package reniec.sechura.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .requestFactory(() -> {
                    org.springframework.http.client.HttpComponentsClientHttpRequestFactory factory = 
                        new org.springframework.http.client.HttpComponentsClientHttpRequestFactory();
                    factory.setConnectTimeout(10000);
                    factory.setReadTimeout(10000);
                    return factory;
                })
                .build();
    }
}
