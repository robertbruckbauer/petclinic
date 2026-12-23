package esy.backend;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

/**
 * @see <a href="https://spring.io/projects/spring-boot">Spring Boot project</a>
 **/
// tag::configuration[]
@Configuration
@PropertySource(
        ignoreResourceNotFound = false,
        value = "classpath:schedule.properties")
@EnableScheduling
// end::configuration[]
public class ScheduleConfiguration implements EndpointAware {

    // tag::clock[]
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
    // end::clock[]
}
