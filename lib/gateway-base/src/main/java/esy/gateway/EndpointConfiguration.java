package esy.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
public class EndpointConfiguration {

    @Bean
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    RestClient backendRestClient(
            @Value("${server.backend.base-url}") final String backendBaseUrl,
            final RestClient.Builder restClientBuilder) {
        return restClientBuilder.baseUrl(backendBaseUrl).build();
    }
}
