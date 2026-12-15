package esy.spring;

import org.junit.jupiter.api.Tag;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.*;

/**
 * Shared {@code @SpringBootTest} stack for GraphQL tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@Tag("slow")
@SpringBootTest
@Transactional
@Rollback(true)
@AutoConfigureGraphQlTester
public @interface GraphqlTest {
}
