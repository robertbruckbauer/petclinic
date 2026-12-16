package esy.app.client;

import esy.api.client.Owner;
import esy.api.client.QOwner;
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

import static esy.EndpointAware.API_OWNER;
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
class OwnerRestApiTest {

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

    static final String OWNER_ID = "b2222222-2222-beef-dead-beefdeadbeef";

    @Autowired
    private OwnerRepository ownerRepository;

    static JsonJpaBuilder<Owner> builderWithName(final String name) {
        return JsonJpaBuilder.of(Owner.class)
                .setValue(QOwner.owner.name, name)
                .setValue(QOwner.owner.title, "Ms.")
                .setValue(QOwner.owner.address, "Bergweg 1, 5400 Hallein")
                .setValue(QOwner.owner.contact, "+43 6452 4456");
    }

    @Test
    void getApiOwnerNoElement() throws Exception {
        assertEquals(0, ownerRepository.count());
        mockMvc.perform(get(API_OWNER)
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
    @Sql("/sql/owner.sql")
    void getApiOwner() throws Exception {
        assertEquals(3, ownerRepository.count());
        mockMvc.perform(get(API_OWNER)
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
                        .value("Dave Milner"))
                .andExpect(jsonPath("$.content[1].name")
                        .value("Emma Milner"))
                .andExpect(jsonPath("$.content[2].name")
                        .value("Toby Elsden"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/owner.sql")
    void getApiOwnerItem() throws Exception {
        assertEquals(3, ownerRepository.count());
        mockMvc.perform(get(API_OWNER + "/search/findAllItem")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].text")
                        .value("Dave Milner"))
                .andExpect(jsonPath("$.content[1].text")
                        .value("Emma Milner"))
                .andExpect(jsonPath("$.content[2].text")
                        .value("Toby Elsden"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Toby",
            "Toby Elsden",
            "Elsden"
    })
    @Sql("/sql/owner.sql")
    void getApiOwnerItemFiltered(final String name) throws Exception {
        assertEquals(3, ownerRepository.count());
        mockMvc.perform(get(API_OWNER + "/search/findAllItem")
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
                        .value("Toby Elsden"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/owner.sql")
    void getApiOwnerById() throws Exception {
        assertEquals(3, ownerRepository.count());
        final var entityId = UUID.fromString(OWNER_ID);
        assertTrue(ownerRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_OWNER + "/{id}", entityId)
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
                        .value("Emma Milner"))
                .andExpect(jsonPath("$.title")
                        .value("Ms."))
                .andExpect(jsonPath("$.address")
                        .value("345 Maple St."))
                .andExpect(jsonPath("$.contact")
                        .value("+43 660 5557683"));
    }

    @Test
    void getApiOwnerByIdNotFound() throws Exception {
        assertEquals(0, ownerRepository.count());
        final var entityId = UUID.fromString(OWNER_ID);
        assertFalse(ownerRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_OWNER + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    void postApiOwner() throws Exception {
        final var name = "Max Mustermann";
        assertFalse(ownerRepository.findOne(QOwner.owner.name.eq(name)).isPresent());
        mockMvc.perform(post(API_OWNER)
                        .content(builderWithName(name)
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
                .andExpect(jsonPath("$.title")
                        .value("Ms."))
                .andExpect(jsonPath("$.address")
                        .value("Bergweg 1, 5400 Hallein"))
                .andExpect(jsonPath("$.contact")
                        .value("+43 6452 4456"));
    }

    @Test
    void putApiOwner() throws Exception {
        final var entityId = UUID.randomUUID();
        final var name = "Bea Musterfrau";
        assertFalse(ownerRepository.findOne(QOwner.owner.name.eq(name)).isPresent());
        mockMvc.perform(put(API_OWNER + "/{id}", entityId)
                        .content(builderWithName(name)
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
    @Sql("/sql/owner.sql")
    void patchApiOwnerName() throws Exception {
        final var entityId = UUID.fromString(OWNER_ID);
        final var name = "Bea Musterfrau";
        assertNotEquals(name, ownerRepository.findById(entityId).orElseThrow().getName());
        mockMvc.perform(patch(API_OWNER + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Owner.class)
                                .setValue(QOwner.owner.name, name)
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
    @Sql("/sql/owner.sql")
    void patchApiOwnerTitle() throws Exception {
        final var entityId = UUID.fromString(OWNER_ID);
        final var title = "Dr.";
        assertNotEquals(title, ownerRepository.findById(entityId).orElseThrow().getTitle());
        mockMvc.perform(patch(API_OWNER + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Owner.class)
                                .setValue(QOwner.owner.title, title)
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
                .andExpect(jsonPath("$.title")
                        .value(title));
    }

    @Test
    @Sql("/sql/owner.sql")
    void patchApiOwnerAddress() throws Exception {
        final var entityId = UUID.fromString(OWNER_ID);
        final var address = "Domplatz 2, 5020 Salzburg";
        assertNotEquals(address, ownerRepository.findById(entityId).orElseThrow().getAddress());
        mockMvc.perform(patch(API_OWNER + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Owner.class)
                                .setValue(QOwner.owner.address, address)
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
                .andExpect(jsonPath("$.address")
                        .value(address));
    }

    @Test
    @Sql("/sql/owner.sql")
    void patchApiOwnerContact() throws Exception {
        final var entityId = UUID.fromString(OWNER_ID);
        final var contact = "me@we.com";
        assertNotEquals(contact, ownerRepository.findById(entityId).orElseThrow().getContact());
        mockMvc.perform(patch(API_OWNER + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Owner.class)
                                .setValue(QOwner.owner.contact, contact)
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
                .andExpect(jsonPath("$.contact")
                        .value(contact));
    }

    @Test
    @Sql("/sql/owner.sql")
    void deleteApiOwner() throws Exception {
        final var entityId = UUID.fromString(OWNER_ID);
        assertTrue(ownerRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_OWNER + "/{id}", entityId)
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
    void deleteApiOwnerNotFound() throws Exception {
        final var entityId = UUID.fromString(OWNER_ID);
        assertFalse(ownerRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_OWNER + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
