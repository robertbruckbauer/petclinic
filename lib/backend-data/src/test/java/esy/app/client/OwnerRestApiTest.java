package esy.app.client;

import esy.api.client.QOwner;
import esy.app.DatabaseCleaner;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.documentationConfiguration;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("slow")
@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith({MockitoExtension.class, RestDocumentationExtension.class})
class OwnerRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DatabaseCleaner databaseCleaner;

    @Autowired
    private OwnerRepository ownerRepository;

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
    @Order(1)
    void getApiOwnerNoElement() throws Exception {
        assertEquals(0, ownerRepository.count());
        mockMvc.perform(get("/api/owner")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0]")
                        .doesNotExist());
    }

    @Test
    @Order(200)
    void postApiOwner() throws Exception {
        final var name = "Max Mustermann";
        assertFalse(ownerRepository.findOne(QOwner.owner.name.eq(name)).isPresent());
        mockMvc.perform(post("/api/owner")
                        .content("""
                                {
                                    "name":"%s",
                                    "title":"Mr.",
                                    "address":"Bergweg 1, 5400 Hallein",
                                    "contact":"+43 6452 4456"
                                }
                                """.formatted(name))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .isNotEmpty())
                .andExpect(jsonPath("$.name")
                        .value(name))
                .andExpect(jsonPath("$.title")
                        .isNotEmpty())
                .andExpect(jsonPath("$.address")
                        .isNotEmpty())
                .andExpect(jsonPath("$.contact")
                        .isNotEmpty());
    }

    @Test
    @Order(201)
    void postApiOwnerConflict() throws Exception {
        final var name = "Max Mustermann";
        assertTrue(ownerRepository.findOne(QOwner.owner.name.eq(name)).isPresent());
        mockMvc.perform(post("/api/owner")
                        .content("""
                                {
                                    "name":"%s",
                                    "title":"Mr.",
                                    "address":"Bergweg 1, 5400 Hallein",
                                    "contact":"+43 6452 4456"
                                }
                                """.formatted(name))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isConflict());
    }

    @Test
    @Order(300)
    void putApiOwner() throws Exception {
        final var name = "Bea Musterfrau";
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertFalse(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(put("/api/owner/" + uuid)
                        .content("""
                                {
                                    "name":"%s",
                                    "title":"Ms.",
                                    "address":"Bergweg 1, 5400 Hallein",
                                    "contact":"+43 6452 4456"
                                }
                                """.formatted(name))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.name")
                        .value(name))
                .andExpect(jsonPath("$.title")
                        .isNotEmpty())
                .andExpect(jsonPath("$.address")
                        .isNotEmpty())
                .andExpect(jsonPath("$.contact")
                        .isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Mia Musterfrau",
            "Bea Musterfrau"
    })
    @Order(400)
    void patchApiOwnerName(final String name) throws Exception {
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertTrue(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(patch("/api/owner/" + uuid)
                        .content("""
                                {
                                    "name":"%s"
                                }
                                """.formatted(name))
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(header()
                        .exists("ETag"))
                .andExpect(jsonPath("$.id")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.name")
                        .value(name));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Domplatz 2, 5020 Salzburg",
            "Bergweg 1, 5400 Hallein"
    })
    @Order(401)
    void patchApiOwnerAddress(final String address) throws Exception {
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertTrue(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(patch("/api/owner/" + uuid)
                        .content("""
                                {
                                    "address":"%s"
                                }
                                """.formatted(address))
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(header()
                        .exists("ETag"))
                .andExpect(jsonPath("$.id")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.address")
                        .value(address));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "me@we.com",
            "+43 6452 4456"
    })
    @Order(402)
    void patchApiOwnerContact(final String contact) throws Exception {
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertTrue(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(patch("/api/owner/" + uuid)
                        .content("""
                                {
                                    "contact":"%s"
                                }
                                """.formatted(contact))
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(header()
                        .exists("ETag"))
                .andExpect(jsonPath("$.id")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.contact")
                        .value(contact));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Dr.",
            "Ms."
    })
    @Order(403)
    void patchApiOwnerTitle(final String title) throws Exception {
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertTrue(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(patch("/api/owner/" + uuid)
                        .content("""
                                {
                                    "title":"%s"
                                }
                                """.formatted(title))
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(header()
                        .exists("ETag"))
                .andExpect(jsonPath("$.id")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.title")
                        .value(title));
    }

    @Test
    @Order(500)
    void getApiOwner() throws Exception {
        assertEquals(2, ownerRepository.count());
        mockMvc.perform(get("/api/owner")
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0]")
                        .exists())
                .andExpect(jsonPath("$.content[1]")
                        .exists())
                .andExpect(jsonPath("$.content[2]")
                        .doesNotExist());
    }

    @Test
    @Order(501)
    void getApiOwnerItem() throws Exception {
        assertEquals(2, ownerRepository.count());
        mockMvc.perform(get("/api/owner/search/findAllItem")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].text")
                        .value("Bea Musterfrau"))
                .andExpect(jsonPath("$.content[1].text")
                        .value("Max Mustermann"))
                .andExpect(jsonPath("$.content[2]")
                        .doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Max",
            "Max Mustermann",
            "Mustermann"
    })
    @Order(502)
    void getApiOwnerItemFiltered(final String name) throws Exception {
        assertEquals(2, ownerRepository.count());
        mockMvc.perform(get("/api/owner/search/findAllItem")
                        .queryParam("name", name)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].text")
                        .value("Max Mustermann"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist());
    }

    @Test
    @Order(503)
    void getApiOwnerById() throws Exception {
        final var name = "Bea Musterfrau";
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertTrue(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(get("/api/owner/" + uuid)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(header()
                        .exists("Vary"))
                .andExpect(header()
                        .string("ETag", "\"8\""))
                .andExpect(jsonPath("$.id")
                        .value(uuid.toString()))
                .andExpect(jsonPath("$.name")
                        .value(name))
                .andExpect(jsonPath("$.title")
                        .isNotEmpty())
                .andExpect(jsonPath("$.address")
                        .isNotEmpty())
                .andExpect(jsonPath("$.contact")
                        .isNotEmpty());
    }

    @Test
    @Order(504)
    void getApiOwnerByIdNotFound() throws Exception {
        final var uuid = UUID.fromString("a1111111-2222-beef-dead-beefdeadbeef");
        assertFalse(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(get("/api/owner/" + uuid)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Order(600)
    void deleteApiOwner() throws Exception {
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertTrue(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(delete("/api/owner/" + uuid)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType("application/json"))
                .andExpect(jsonPath("$.id")
                        .value(uuid.toString()));
    }

    @Test
    @Order(601)
    void deleteApiOwnerNotFound() throws Exception {
        final var uuid = UUID.fromString("a1111111-1111-beef-dead-beefdeadbeef");
        assertFalse(ownerRepository.findById(uuid).isPresent());
        mockMvc.perform(delete("/api/owner/" + uuid))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Order(999)
    void cleanup() {
        assertDoesNotThrow(databaseCleaner::cleanDatabase);
    }
}