package esy.backend;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication(scanBasePackages = "esy")
public class BackendRunner {

    public static void main(final String[] args) {
        final var builder = new SpringApplicationBuilder(BackendRunner.class);
        builder.run(args);
    }
}
