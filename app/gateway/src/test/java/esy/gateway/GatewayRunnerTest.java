package esy.gateway;

import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import esy.rest.JsonJpaMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("slow")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.backend.base-url=http://127.0.0.1:0")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(MockitoExtension.class)
public class GatewayRunnerTest {

    @Value(value = "${local.server.port}")
    private int port;

    String toGatewayUrl(final String path) {
        return "http://localhost:" + port + path;
    }

    Playwright playwright() {
        final var options = new Playwright.CreateOptions()
                // https://playwright.dev/java/docs/browsers#skip-browser-downloads
                .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"));
        return Playwright.create(options);
    }

    @Test
    void healthApi() {
        try (final var playwright = playwright()) {
            final var req = playwright.request().newContext();
            final var res = req.get(toGatewayUrl("/actuator/health"));
            assertThat(res.status(), equalTo(HttpStatus.OK.value()));
            final var rootNode = new JsonJpaMapper().parseJsonNode(res.text());
            assertEquals("UP",
                    rootNode.path("status").asString());
            assertEquals("liveness",
                    rootNode.path("groups").get(0).asString());
            assertEquals("readiness",
                    rootNode.path("groups").get(1).asString());
        }
    }

    @Test
    void retailRoute() {
        try (final var playwright = playwright()) {
            final var req = playwright.request().newContext();
            final var res = req.post(toGatewayUrl("/retail/sale"), RequestOptions.create()
                    .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .setData("{}"));
            assertEquals(HttpStatus.BAD_REQUEST.value(), res.status());
        }
    }
}
