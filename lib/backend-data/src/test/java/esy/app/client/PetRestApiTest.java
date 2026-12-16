package esy.app.client;

import esy.api.client.Pet;
import esy.api.client.QPet;
import esy.api.shared.Sex;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static esy.EndpointAware.API_OWNER;
import static esy.EndpointAware.API_PET;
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
class PetRestApiTest {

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

    static final String OWNER_ID = "b1111111-1111-beef-dead-beefdeadbeef";
    static final String OWNER_WITH_PET_ID = "b2222222-2222-beef-dead-beefdeadbeef";
    static final String PET_ID = "c1111111-1111-beef-dead-beefdeadbeef";

    @Autowired
    private PetRepository petRepository;

    @Test
    @Sql("/sql/owner.sql")
    void getApiPetNoElement() throws Exception {
        assertEquals(0, petRepository.count());
        mockMvc.perform(get(API_PET)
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
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void getApiPet() throws Exception {
        assertEquals(3, petRepository.count());
        mockMvc.perform(get(API_PET)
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
                        .value("Garfield"))
                .andExpect(jsonPath("$.content[1].name")
                        .value("Odi"))
                .andExpect(jsonPath("$.content[2].name")
                        .value("Tom"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void getApiPetItem() throws Exception {
        assertEquals(3, petRepository.count());
        mockMvc.perform(get(API_PET + "/search/findAllItem")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].text")
                        .value("Cat 'Garfield'"))
                .andExpect(jsonPath("$.content[1].text")
                        .value("Dog 'Odi'"))
                .andExpect(jsonPath("$.content[2].text")
                        .value("Cat 'Tom'"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void getApiPetItemFiltered() throws Exception {
        assertEquals(3, petRepository.count());
        mockMvc.perform(get(API_PET + "/search/findAllItem")
                        .queryParam("name", "Odi")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].text")
                        .value("Dog 'Odi'"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void getApiPetById() throws Exception {
        assertEquals(3, petRepository.count());
        final var entityId = UUID.fromString(PET_ID);
        assertTrue(petRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_PET + "/{id}", entityId)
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
                        .value("Odi"))
                .andExpect(jsonPath("$.born")
                        .value("2021-04-01"))
                .andExpect(jsonPath("$.species")
                        .value("Dog"))
                .andExpect(jsonPath("$.sex")
                        .value("M"))
                .andExpect(jsonPath("$.ownerItem.value")
                        .value(OWNER_WITH_PET_ID))
                .andExpect(jsonPath("$.ownerItem.text")
                        .value("Emma Milner"));
    }

    @Test
    void getApiPetByIdNotFound() throws Exception {
        assertEquals(0, petRepository.count());
        final var entityId = UUID.fromString(PET_ID);
        assertFalse(petRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_PET + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void getApiPetByOwner() throws Exception {
        assertEquals(3, petRepository.count());
        mockMvc.perform(get(API_PET)
                        .queryParam("sort", "name,asc")
                        .queryParam("owner.id", OWNER_WITH_PET_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].name")
                        .value("Garfield"))
                .andExpect(jsonPath("$.content[1].name")
                        .value("Odi"))
                .andExpect(jsonPath("$.content[2].name")
                        .value("Tom"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void getApiPetByOwnerEmpty() throws Exception {
        assertEquals(3, petRepository.count());
        mockMvc.perform(get(API_PET)
                        .queryParam("owner.id", OWNER_ID)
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
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void getApiPetOwner() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        assertTrue(petRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_PET + "/{id}/owner", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id")
                        .value(OWNER_WITH_PET_ID))
                .andExpect(jsonPath("$.name")
                        .value("Emma Milner"));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void postApiPet() throws Exception {
        final var name = "Roger";
        assertFalse(petRepository.findOne(QPet.pet.name.eq(name)).isPresent());
        mockMvc.perform(post(API_PET)
                        .content(JsonJpaBuilder.of(Pet.class)
                                .setPath(QPet.pet.owner, API_OWNER, OWNER_ID)
                                .setValue(QPet.pet.name, name)
                                .setValue(QPet.pet.born, "2021-04-22")
                                .setValue(QPet.pet.species, "Rat")
                                .setValue(QPet.pet.sex, Sex.M)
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
                .andExpect(jsonPath("$.ownerItem.value")
                        .value(OWNER_ID))
                .andExpect(jsonPath("$.name")
                        .value(name))
                .andExpect(jsonPath("$.born")
                        .value("2021-04-22"))
                .andExpect(jsonPath("$.species")
                        .value("Rat"))
                .andExpect(jsonPath("$.sex")
                        .value("M"));
    }

    @Test
    @Sql("/sql/owner.sql")
    void putApiPet() throws Exception {
        final var entityId = UUID.randomUUID();
        final var name = "Anita";
        assertFalse(petRepository.findOne(QPet.pet.name.eq(name)).isPresent());
        mockMvc.perform(put(API_PET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Pet.class)
                                .setPath(QPet.pet.owner, API_OWNER, OWNER_ID)
                                .setValue(QPet.pet.name, name)
                                .setValue(QPet.pet.born, "2021-04-27")
                                .setValue(QPet.pet.species, "Rat")
                                .setValue(QPet.pet.sex, Sex.F)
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
                .andExpect(jsonPath("$.ownerItem.value")
                        .value(OWNER_ID))
                .andExpect(jsonPath("$.name")
                        .value(name))
                .andExpect(jsonPath("$.sex")
                        .value("F"));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void patchApiPetName() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        final var name = "Atina";
        assertNotEquals(name, petRepository.findById(entityId).orElseThrow().getName());
        mockMvc.perform(patch(API_PET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Pet.class)
                                .setValue(QPet.pet.name, name)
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
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void patchApiPetBorn() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        final var born = "2020-03-26";
        assertNotEquals(born, Pet.DATE_FORMATTER.format(petRepository.findById(entityId).orElseThrow().getBorn()));
        mockMvc.perform(patch(API_PET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Pet.class)
                                .setValue(QPet.pet.born, born)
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
                .andExpect(jsonPath("$.born")
                        .value(born));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void patchApiPetSpecies() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        final var species = "Pig";
        assertNotEquals(species, petRepository.findById(entityId).orElseThrow().getSpecies());
        mockMvc.perform(patch(API_PET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Pet.class)
                                .setValue(QPet.pet.species, species)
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
                .andExpect(jsonPath("$.species")
                        .value(species));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void patchApiPetSex() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        final var sex = Sex.F;
        assertNotEquals(sex, petRepository.findById(entityId).orElseThrow().getSex());
        mockMvc.perform(patch(API_PET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Pet.class)
                                .setValue(QPet.pet.sex, sex)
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
                .andExpect(jsonPath("$.sex")
                        .value(sex.name()));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void patchApiPetOwner() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        assertNotEquals(UUID.fromString(OWNER_ID), petRepository.findById(entityId).orElseThrow().getOwner().getId());
        mockMvc.perform(patch(API_PET + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Pet.class)
                                .setPath(QPet.pet.owner, API_OWNER, OWNER_ID)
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
                .andExpect(jsonPath("$.ownerItem.value")
                        .value(OWNER_ID));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void deleteApiPet() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        assertTrue(petRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_PET + "/{id}", entityId)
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
    void deleteApiPetNotFound() throws Exception {
        final var entityId = UUID.fromString(PET_ID);
        assertFalse(petRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_PET + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
