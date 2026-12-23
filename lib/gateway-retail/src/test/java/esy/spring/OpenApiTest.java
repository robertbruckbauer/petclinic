package esy.spring;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import java.lang.annotation.*;
import java.time.Duration;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Tag("slow")
@SpringBootTest(classes = OpenApiTest.Configuration.class)
@AutoConfigureMockMvc(addFilters = false)
public @interface OpenApiTest {

    @SpringBootApplication(scanBasePackages = "esy.gateway")
    class Configuration {

        @Bean(initMethod = "start", destroyMethod = "stop")
        GenericContainer<?> backendContainer() {
            return new GenericContainer<>(DockerImageName.parse(System.getProperty("server.backend.image")))
                    .withExposedPorts(8080)
                    .withEnv("SPRING_DATASOURCE_URL", "jdbc:hsqldb:mem:db")
                    .waitingFor(Wait.forHttp("/actuator/health/readiness").forStatusCode(200)
                            .withStartupTimeout(Duration.ofMinutes(3)));
        }

        @Bean
        DynamicPropertyRegistrar backendProperties(final GenericContainer<?> backendContainer) {
            return registry -> registry.add("server.backend.base-url",
                    () -> "http://" + backendContainer.getHost() + ":" + backendContainer.getMappedPort(8080));
        }
    }
}
