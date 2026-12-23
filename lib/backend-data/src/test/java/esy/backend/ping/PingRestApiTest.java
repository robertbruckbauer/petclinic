package esy.backend.ping;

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
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static esy.backend.EndpointAware.API_PING;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.prettyPrint;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessResponse;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessRequest;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.documentationConfiguration;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;

@RestApiTest
@ExtendWith(RestDocumentationExtension.class)
class PingRestApiTest {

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

    static final String PING_ID = "a1111111-1111-beef-dead-beefdeadbeef";

    @Autowired
    private PingRepository pingRepository;

    @Test
    void getApiPingNotAllowed() throws Exception {
        mockMvc.perform(get(API_PING)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isMethodNotAllowed());
    }

    @Test
    void postApiPingNotAllowed() throws Exception {
        mockMvc.perform(post(API_PING)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isMethodNotAllowed());
    }

    @Test
    void putApiPing() throws Exception {
        assertEquals(0, pingRepository.count());
        final var entityId = UUID.fromString(PING_ID);
        mockMvc.perform(put(API_PING + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.at")
                        .exists());
        assertTrue(pingRepository.existsById(entityId));
    }

    @Test
    @Sql("/sql/ping.sql")
    void putApiPingAgain() throws Exception {
        assertEquals(2, pingRepository.count());
        final var entityId = UUID.fromString(PING_ID);
        final var before = pingRepository.findById(entityId).orElseThrow().getAt();
        mockMvc.perform(put(API_PING + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.at")
                        .exists());
        assertEquals(2, pingRepository.count());
        assertTrue(pingRepository.findById(entityId).orElseThrow().getAt().isAfter(before));
    }

    @Test
    @Sql("/sql/ping.sql")
    void getApiPingById() throws Exception {
        assertEquals(2, pingRepository.count());
        final var entityId = UUID.fromString(PING_ID);
        mockMvc.perform(get(API_PING + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.at")
                        .value("2024-04-22T10:15:30.000000000"));
    }

    @Test
    void getApiPingByIdNotFound() throws Exception {
        final var entityId = UUID.fromString(PING_ID);
        assertFalse(pingRepository.existsById(entityId));
        mockMvc.perform(get(API_PING + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Sql("/sql/ping.sql")
    void deleteApiPingNotAllowed() throws Exception {
        final var entityId = UUID.fromString(PING_ID);
        assertTrue(pingRepository.existsById(entityId));
        mockMvc.perform(delete(API_PING + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isMethodNotAllowed());
        assertTrue(pingRepository.existsById(entityId));
    }
}
