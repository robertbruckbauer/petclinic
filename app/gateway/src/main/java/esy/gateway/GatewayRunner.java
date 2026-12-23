package esy.gateway;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication(scanBasePackages = "esy.gateway")
public class GatewayRunner {

    public static void main(final String[] args) {
        final var builder = new SpringApplicationBuilder(GatewayRunner.class);
        builder.run(args);
    }
}
