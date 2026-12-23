package esy.backend.location;

import esy.api.location.Location;
import esy.api.location.QLocation;
import esy.rest.JsonJpaBuilder;
import esy.spring.RestApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static esy.backend.EndpointAware.API_LOCATION;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.documentationConfiguration;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.prettyPrint;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessRequest;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.preprocessResponse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RestApiTest
@ExtendWith(RestDocumentationExtension.class)
class LocationRestApiTest {

    static final String LOCATION_ID = "a2c32479-a001-06e4-161d-9a0e2228173b";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LocationRepository locationRepository;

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
    void getApiLocationNoElement() throws Exception {
        assertEquals(0, locationRepository.count());
        mockMvc.perform(get(API_LOCATION)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/location.sql")
    void getApiLocation() throws Exception {
        assertEquals(3, locationRepository.count());
        mockMvc.perform(get(API_LOCATION)
                        .param("sort", "externalId,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].externalId")
                        .value("POS-A"))
                .andExpect(jsonPath("$.content[1].externalId")
                        .value("POS-B"))
                .andExpect(jsonPath("$.content[2].externalId")
                        .value("POS-C"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/location.sql")
    void getApiLocationById() throws Exception {
        assertEquals(3, locationRepository.count());
        final var entityId = UUID.fromString(LOCATION_ID);
        assertTrue(locationRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_LOCATION + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.externalId")
                        .value("POS-A"));
    }

    @Test
    void getApiLocationByIdNotFound() throws Exception {
        assertEquals(0, locationRepository.count());
        final var entityId = UUID.fromString(LOCATION_ID);
        assertFalse(locationRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_LOCATION + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    void postApiLocation() throws Exception {
        final var externalId = "POS-X";
        assertFalse(locationRepository.findOne(QLocation.location.externalId.eq(externalId)).isPresent());
        mockMvc.perform(post(API_LOCATION)
                        .content(JsonJpaBuilder.of(Location.class)
                                .setValue(QLocation.location.externalId, externalId)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .isNotEmpty())
                .andExpect(jsonPath("$.externalId")
                        .value(externalId));
    }

    @Test
    void putApiLocation() throws Exception {
        final var entityId = UUID.randomUUID();
        final var externalId = "POS-X";
        assertFalse(locationRepository.findOne(QLocation.location.externalId.eq(externalId)).isPresent());
        mockMvc.perform(put(API_LOCATION + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Location.class)
                                .setValue(QLocation.location.externalId, externalId)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.externalId")
                        .value(externalId));
    }

    @Test
    @Sql("/sql/location.sql")
    void patchApiLocationExternalId() throws Exception {
        final var entityId = UUID.fromString(LOCATION_ID);
        final var externalId = "POS-Z";
        assertNotEquals(externalId, locationRepository.findById(entityId).orElseThrow().getExternalId());
        mockMvc.perform(patch(API_LOCATION + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Location.class)
                                .setValue(QLocation.location.externalId, externalId)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.externalId")
                        .value(externalId));
    }

    @Test
    @Sql("/sql/location.sql")
    void deleteApiLocation() throws Exception {
        final var entityId = UUID.fromString(LOCATION_ID);
        assertTrue(locationRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_LOCATION + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()));
    }

    @Test
    void deleteApiLocationNotFound() throws Exception {
        final var entityId = UUID.fromString(LOCATION_ID);
        assertFalse(locationRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_LOCATION + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
