package esy.backend;

import esy.spring.RestApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import static esy.backend.EndpointAware.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.prettyPrint;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessResponse;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessRequest;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.documentationConfiguration;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;

@RestApiTest
@ExtendWith(RestDocumentationExtension.class)
class EndpointRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void setUp(final WebApplicationContext webApplicationContext,
               final RestDocumentationContextProvider restDocumentation) {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(documentationConfiguration(restDocumentation))
                .alwaysDo(document("{method-name}",
                        preprocessRequest(prettyPrint()),
                        preprocessResponse(prettyPrint())))
                .build();
    }

    @Test
    void getBaseNotFound() throws Exception {
        mockMvc.perform(get(ROOT_PATH))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/actuator/mappings",
            "/actuator/liquibase",
            "/actuator/sessions"
    })
    void getPageNotFound(final String path) throws Exception {
        // Disabled in printer.properties
        mockMvc.perform(get(path)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    void getHealthz() throws Exception {
        mockMvc.perform(get(HEALTHZ_PATH))
                .andDo(print())
                .andExpect(status()
                        .isOk());
    }

    @Test
    void getHealth() throws Exception {
        // Enabled in endpoint.properties
        mockMvc.perform(get("/actuator/health")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status")
                        .value("UP"));
    }

    @Test
    void getHealthLiveness() throws Exception {
        // Enabled in endpoint.properties
        mockMvc.perform(get("/actuator/health/liveness")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status")
                        .value("UP"));
    }

    @Test
    void getHealthReadiness() throws Exception {
        // Enabled in endpoint.properties
        mockMvc.perform(get("/actuator/health/readiness")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status")
                        .value("UP"));
    }

    @Test
    void home() throws Exception {
        mockMvc.perform(get(HOME_PATH))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .exists(HttpHeaders.CACHE_CONTROL));
    }

    @Test
    void getVersionJson() throws Exception {
        mockMvc.perform(get(VERSION_PATH)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .exists(HttpHeaders.CACHE_CONTROL))
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.major")
                        .isNotEmpty())
                .andExpect(jsonPath("$.minor")
                        .isNotEmpty())
                .andExpect(jsonPath("$.version")
                        .isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            VERSION_PATH,
            VERSION_PATH + ".adoc"
    })
    void getVersionAdoc(final String uri) throws Exception {
        final var adoc = mockMvc.perform(get(uri)
                        .accept(MediaType.parseMediaType("text/asciidoc")))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .exists(HttpHeaders.CACHE_CONTROL))
                .andExpect(content()
                        .contentType("text/asciidoc;charset=UTF-8"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertNotNull(adoc);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            VERSION_PATH,
            VERSION_PATH + ".html"
    })
    void getVersionHtml(final String uri) throws Exception {
        final var html = mockMvc.perform(get(uri)
                        .accept(MediaType.parseMediaType("text/html")))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .exists(HttpHeaders.CACHE_CONTROL))
                .andExpect(content()
                        .contentType("text/html;charset=UTF-8"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertNotNull(html);
        assertTrue(html.startsWith("<span id=\"version\">"));
        assertTrue(html.endsWith("</span><br/>\n"));
    }
}
