package esy.spring;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.*;

/**
 * Shared {@code @SpringBootTest} stack for REST API tests.
 * Does not configure Spring REST Docs — each test class opts in explicitly when snippets are required.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Tag("slow")
@SpringBootTest
@Transactional
@Rollback(true)
@AutoConfigureMockMvc(addFilters = false)
public @interface RestApiTest {
}
