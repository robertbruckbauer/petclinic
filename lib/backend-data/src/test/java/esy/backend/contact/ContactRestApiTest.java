package esy.backend.contact;

import esy.api.contact.Contact;
import esy.api.contact.QContact;
import esy.api.shared.Address;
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

import static esy.backend.EndpointAware.API_CONTACT;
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
class ContactRestApiTest {

    static final String CONTACT_ID = "22b57b9d-a001-1e47-555c-486f8862d91f";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactRepository contactRepository;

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
    void getApiContactNoElement() throws Exception {
        assertEquals(0, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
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
    @Sql("/sql/contact.sql")
    void getApiContact() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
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
                        .value("Max Mustermann"))
                .andExpect(jsonPath("$.content[1].name")
                        .value("Mia Musterfrau"))
                .andExpect(jsonPath("$.content[2].name")
                        .value("Tom Bombadil"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactById() throws Exception {
        assertEquals(3, contactRepository.count());
        final var entityId = UUID.fromString(CONTACT_ID);
        assertTrue(contactRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_CONTACT + "/{id}", entityId)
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
                        .value("Max Mustermann"))
                .andExpect(jsonPath("$.title")
                        .value("Dr."))
                .andExpect(jsonPath("$.address.street")
                        .value("Hauptstrasse 1"))
                .andExpect(jsonPath("$.address.zip")
                        .value("5020"))
                .andExpect(jsonPath("$.address.city")
                        .value("Salzburg"))
                .andExpect(jsonPath("$.address.country")
                        .value("AT"));
    }

    @Test
    void getApiContactByIdNotFound() throws Exception {
        assertEquals(0, contactRepository.count());
        final var entityId = UUID.fromString(CONTACT_ID);
        assertFalse(contactRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_CONTACT + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    void postApiContact() throws Exception {
        final var name = "Luke Skywalker";
        final var title = "Jedi";
        assertFalse(contactRepository.findOne(QContact.contact.name.eq(name)).isPresent());
        mockMvc.perform(post(API_CONTACT)
                        .content(JsonJpaBuilder.of(Contact.class)
                                .setValue(QContact.contact.name, name)
                                .setValue(QContact.contact.title, title)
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
                        .value(title));
    }

    @Test
    void putApiContact() throws Exception {
        final var entityId = UUID.randomUUID();
        final var name = "Luke Skywalker";
        final var title = "Jedi";
        assertFalse(contactRepository.findOne(QContact.contact.name.eq(name)).isPresent());
        mockMvc.perform(put(API_CONTACT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Contact.class)
                                .setValue(QContact.contact.name, name)
                                .setValue(QContact.contact.title, title)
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
                        .value(name))
                .andExpect(jsonPath("$.title")
                        .value(title));
    }

    @Test
    @Sql("/sql/contact.sql")
    void patchApiContactName() throws Exception {
        final var entityId = UUID.fromString(CONTACT_ID);
        final var name = "Luke Skywalker";
        assertNotEquals(name, contactRepository.findById(entityId).orElseThrow().getName());
        mockMvc.perform(patch(API_CONTACT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Contact.class)
                                .setValue(QContact.contact.name, name)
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
    @Sql("/sql/contact.sql")
    void patchApiContactTitle() throws Exception {
        final var entityId = UUID.fromString(CONTACT_ID);
        final var title = "Jedi";
        assertNotEquals(title, contactRepository.findById(entityId).orElseThrow().getTitle());
        mockMvc.perform(patch(API_CONTACT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Contact.class)
                                .setValue(QContact.contact.title, title)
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
    @Sql("/sql/contact.sql")
    void patchApiContactAddress() throws Exception {
        final var entityId = UUID.fromString(CONTACT_ID);
        final var address = Address.of("Ringstrasse 10|1010|Wien|AT", '|');
        assertNotEquals(address, contactRepository.findById(entityId).orElseThrow().getAddress());
        mockMvc.perform(patch(API_CONTACT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Contact.class)
                                .setValue(QContact.contact.address, address)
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
                .andExpect(jsonPath("$.address.street")
                        .value(address.getStreet()))
                .andExpect(jsonPath("$.address.zip")
                        .value(address.getZip()))
                .andExpect(jsonPath("$.address.city")
                        .value(address.getCity()))
                .andExpect(jsonPath("$.address.country")
                        .value(address.getCountry()));
    }

    @Test
    @Sql("/sql/contact.sql")
    void deleteApiContact() throws Exception {
        final var entityId = UUID.fromString(CONTACT_ID);
        assertTrue(contactRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_CONTACT + "/{id}", entityId)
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
    void deleteApiContactNotFound() throws Exception {
        final var entityId = UUID.fromString(CONTACT_ID);
        assertFalse(contactRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_CONTACT + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
