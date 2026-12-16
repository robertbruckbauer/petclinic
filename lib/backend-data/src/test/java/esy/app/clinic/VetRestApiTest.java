package esy.app.clinic;

import esy.api.clinic.QVet;
import esy.api.clinic.Vet;
import esy.rest.JsonJpaBuilder;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static esy.EndpointAware.API_VET;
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
class VetRestApiTest {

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

    static final String VET_ID = "d1111111-1111-beef-dead-beefdeadbeef";

    @Autowired
    private VetRepository vetRepository;

    @Test
    void getApiVetNoElement() throws Exception {
        assertEquals(0, vetRepository.count());
        mockMvc.perform(get(API_VET)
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
    @Sql("/sql/vet.sql")
    void getApiVet() throws Exception {
        assertEquals(3, vetRepository.count());
        mockMvc.perform(get(API_VET)
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].name")
                        .value("Alex Fleming"))
                .andExpect(jsonPath("$.content[1].name")
                        .value("Mark Allen"))
                .andExpect(jsonPath("$.content[2].name")
                        .value("Phillip Dick"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/vet.sql")
    void getApiVetItem() throws Exception {
        assertEquals(3, vetRepository.count());
        mockMvc.perform(get(API_VET + "/search/findAllItem")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].text")
                        .value("Alex Fleming"))
                .andExpect(jsonPath("$.content[1].text")
                        .value("Mark Allen"))
                .andExpect(jsonPath("$.content[2].text")
                        .value("Phillip Dick"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Alex",
            "Alex Fleming",
            "Fleming"
    })
    @Sql("/sql/vet.sql")
    void getApiVetItemFiltered(final String name) throws Exception {
        assertEquals(3, vetRepository.count());
        mockMvc.perform(get(API_VET + "/search/findAllItem")
                        .queryParam("name", name)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].text")
                        .value("Alex Fleming"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/vet.sql")
    void getApiVetById() throws Exception {
        assertEquals(3, vetRepository.count());
        final var entityId = UUID.fromString(VET_ID);
        assertTrue(vetRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_VET + "/{id}", entityId)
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
                .andExpect(jsonPath("$.name")
                        .value("Alex Fleming"))
                .andExpect(jsonPath("$.allSkill[0]")
                        .value("Dentistry"))
                .andExpect(jsonPath("$.allSkill[1]")
                        .value("Surgery"))
                .andExpect(jsonPath("$.allSkill[2]")
                        .doesNotExist())
                .andExpect(jsonPath("$.allSpecies[0]")
                        .value("Cat"))
                .andExpect(jsonPath("$.allSpecies[1]")
                        .value("Dog"))
                .andExpect(jsonPath("$.allSpecies[2]")
                        .doesNotExist());
    }

    @Test
    void getApiVetByIdNotFound() throws Exception {
        assertEquals(0, vetRepository.count());
        final var entityId = UUID.fromString(VET_ID);
        assertFalse(vetRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_VET + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    void postApiVet() throws Exception {
        final var name = "Lisa Simpson";
        assertFalse(vetRepository.findOne(QVet.vet.name.eq(name)).isPresent());
        mockMvc.perform(post(API_VET)
                        .content(JsonJpaBuilder.of(Vet.class)
                                .setValue(QVet.vet.name, name)
                                .setArray(QVet.vet.allSkill, "Surgery")
                                .setArray(QVet.vet.allSpecies, "Cat", "Dog")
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
                .andExpect(jsonPath("$.name")
                        .value(name))
                .andExpect(jsonPath("$.allSkill[0]")
                        .value("Surgery"))
                .andExpect(jsonPath("$.allSpecies[1]")
                        .value("Dog"));
    }

    @Test
    void putApiVet() throws Exception {
        final var entityId = UUID.randomUUID();
        final var name = "Lisa Simpson";
        assertFalse(vetRepository.findOne(QVet.vet.name.eq(name)).isPresent());
        mockMvc.perform(put(API_VET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Vet.class)
                                .setValue(QVet.vet.name, name)
                                .setArray(QVet.vet.allSkill, "Surgery")
                                .setArray(QVet.vet.allSpecies, "Cat", "Dog")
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
                .andExpect(jsonPath("$.name")
                        .value(name));
    }

    @Test
    @Sql("/sql/vet.sql")
    void patchApiVetName() throws Exception {
        final var entityId = UUID.fromString(VET_ID);
        final var name = "Lisa Simpson";
        assertNotEquals(name, vetRepository.findById(entityId).orElseThrow().getName());
        mockMvc.perform(patch(API_VET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Vet.class)
                                .setValue(QVet.vet.name, name)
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
                .andExpect(jsonPath("$.name")
                        .value(name));
    }

    @Test
    @Sql("/sql/vet.sql")
    void patchApiVetSkill() throws Exception {
        final var entityId = UUID.fromString(VET_ID);
        assertEquals(2, vetRepository.findById(entityId).orElseThrow().getAllSkill().size());
        mockMvc.perform(patch(API_VET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Vet.class)
                                .setArray(QVet.vet.allSkill, "Z", "A")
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
                .andExpect(jsonPath("$.allSkill[0]")
                        .value("A"))
                .andExpect(jsonPath("$.allSkill[1]")
                        .value("Z"))
                .andExpect(jsonPath("$.allSkill[2]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/vet.sql")
    void patchApiVetSpecies() throws Exception {
        final var entityId = UUID.fromString(VET_ID);
        assertEquals(2, vetRepository.findById(entityId).orElseThrow().getAllSpecies().size());
        mockMvc.perform(patch(API_VET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Vet.class)
                                .setArray(QVet.vet.allSpecies, "Rat", "Pig")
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
                .andExpect(jsonPath("$.allSpecies[0]")
                        .value("Pig"))
                .andExpect(jsonPath("$.allSpecies[1]")
                        .value("Rat"))
                .andExpect(jsonPath("$.allSpecies[2]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/vet.sql")
    void deleteApiVet() throws Exception {
        final var entityId = UUID.fromString(VET_ID);
        assertTrue(vetRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_VET + "/{id}", entityId)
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
    void deleteApiVetNotFound() throws Exception {
        final var entityId = UUID.fromString(VET_ID);
        assertFalse(vetRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_VET + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
