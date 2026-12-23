package esy.backend.contact;

import esy.api.contact.Contact;
import esy.api.contact.QContact;
import esy.rest.JsonJpaBuilder;
import esy.spring.RestApiTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static esy.backend.EndpointAware.API_CONTACT;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("feature")
@RestApiTest
class ContactRestApiCachingTest {

    private static final String CONTACT_ID = "22b57b9d-a001-1e47-555c-486f8862d91f";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactByIdETagMatchesVersion() throws Exception {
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
                .andExpect(jsonPath("$.version")
                        .value(0))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()));
    }

    @Test
    @Sql("/sql/contact.sql")
    void patchApiContactWithMatchingIfMatch() throws Exception {
        final var entityId = UUID.fromString(CONTACT_ID);
        final var name = "Luke Skywalker";
        assertNotEquals(name, contactRepository.findById(entityId).orElseThrow().getName());
        mockMvc.perform(patch(API_CONTACT + "/{id}", entityId)
                        .header(HttpHeaders.IF_MATCH, "\"0\"")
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
                .andExpect(jsonPath("$.version")
                        .value(0))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.name")
                        .value(name))
                .andReturn();
        // Spring Data REST may already have merged the patch into
        // the managed entity before the ETag check gets invoked.
        entityManager.flush();
        mockMvc.perform(get(API_CONTACT + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .string("ETag", "\"1\""))
                .andExpect(jsonPath("$.version")
                        .value(1))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.name")
                        .value(name));
    }

    @Test
    @Sql("/sql/contact.sql")
    void patchApiContactWithStaleIfMatch() throws Exception {
        final var entityId = UUID.fromString(CONTACT_ID);
        final var name = "Luke Skywalker";
        assertNotEquals(name, contactRepository.findById(entityId).orElseThrow().getName());
        mockMvc.perform(patch(API_CONTACT + "/{id}", entityId)
                        .header(HttpHeaders.IF_MATCH, "\"999\"")
                        .content(JsonJpaBuilder.of(Contact.class)
                                .setValue(QContact.contact.name, name)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isPreconditionFailed())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.status")
                        .value(412))
                .andExpect(jsonPath("$.detail")
                        .isNotEmpty());
        // Spring Data REST may already have merged the patch into
        // the managed entity before the ETag check fails — discard
        // that dirty state without flushing it to the database.
        entityManager.clear();
        mockMvc.perform(get(API_CONTACT + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.version")
                        .value(0))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.name")
                        .value("Max Mustermann"));
    }
}
