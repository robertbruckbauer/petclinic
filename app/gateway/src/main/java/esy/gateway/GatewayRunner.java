package esy.gateway;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication(scanBasePackages = "esy.gateway")
public class GatewayRunner {

    @Bean
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    public static void main(final String[] args) {
        final var builder = new SpringApplicationBuilder(GatewayRunner.class);
        builder.run(args);
    }
}
