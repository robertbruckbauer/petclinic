package esy.backend.pick;

import esy.api.pick.Pick;
import esy.api.pick.QPick;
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

import static esy.backend.EndpointAware.API_PICK;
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
class PickRestApiTest {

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

    static final String PICK_ART = "TEST";

    @Autowired
    private PickRepository pickRepository;

    static String json(final long code, final String name, final String text) {
        return JsonJpaBuilder.of(Pick.class)
                .setValue(QPick.pick.code, code)
                .setValue(QPick.pick.name, name)
                .setValue(QPick.pick.text, text)
                .writeJson();
    }

    @Test
    void getApiPickNoElement() throws Exception {
        assertEquals(0, pickRepository.count(PICK_ART));
        mockMvc.perform(get(API_PICK + "/{art}", PICK_ART)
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
    @Sql("/sql/enum.sql")
    void getApiPick() throws Exception {
        assertEquals(3, pickRepository.count(PICK_ART));
        mockMvc.perform(get(API_PICK + "/{art}", PICK_ART)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].value")
                        .value("A"))
                .andExpect(jsonPath("$.content[0].code")
                        .value(0))
                .andExpect(jsonPath("$.content[0].name")
                        .value("A"))
                .andExpect(jsonPath("$.content[0].text")
                        .value("Alpha"))
                .andExpect(jsonPath("$.content[1].name")
                        .value("B"))
                .andExpect(jsonPath("$.content[1].code")
                        .value(1))
                .andExpect(jsonPath("$.content[1].text")
                        .value("Beta"))
                .andExpect(jsonPath("$.content[2].name")
                        .value("C"))
                .andExpect(jsonPath("$.content[2].code")
                        .value(2))
                .andExpect(jsonPath("$.content[2].text")
                        .value("Gamma"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql("/sql/enum.sql")
    void postApiPick() throws Exception {
        assertEquals(3, pickRepository.count(PICK_ART));
        mockMvc.perform(post(API_PICK + "/{art}", PICK_ART)
                        .content(json(3L, "D", "Delta"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.value")
                        .value("D"))
                .andExpect(jsonPath("$.art")
                        .value(PICK_ART))
                .andExpect(jsonPath("$.code")
                        .value(3))
                .andExpect(jsonPath("$.name")
                        .value("D"))
                .andExpect(jsonPath("$.text")
                        .value("Delta"));
        assertEquals(4, pickRepository.count(PICK_ART));
    }

    @Test
    @Sql("/sql/enum.sql")
    void putApiPick() throws Exception {
        assertEquals("A", pickRepository.findByCode(PICK_ART, 0L).orElseThrow().getName());
        mockMvc.perform(put(API_PICK + "/{art}/{code}", PICK_ART, 0)
                        .content(json(0L, "A1", "Alpha Eins"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.value")
                        .value("A1"))
                .andExpect(jsonPath("$.code")
                        .value(0))
                .andExpect(jsonPath("$.name")
                        .value("A1"))
                .andExpect(jsonPath("$.text")
                        .value("Alpha Eins"));
    }

    @Test
    @Sql("/sql/enum.sql")
    void putApiPickNotFound() throws Exception {
        assertTrue(pickRepository.findByCode(PICK_ART, 26L).isEmpty());
        mockMvc.perform(put(API_PICK + "/{art}/{code}", PICK_ART, 26)
                        .content(json(26L, "Z", "Zeta"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Sql("/sql/enum.sql")
    void deleteApiPick() throws Exception {
        assertTrue(pickRepository.findByCode(PICK_ART, 0L).isPresent());
        mockMvc.perform(delete(API_PICK + "/{art}/{code}", PICK_ART, 0)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.value")
                        .value("A"))
                .andExpect(jsonPath("$.code")
                        .value(0))
                .andExpect(jsonPath("$.name")
                        .value("A"))
                .andExpect(jsonPath("$.text")
                        .value("Alpha"));
    }

    @Test
    void deleteApiPickNotFound() throws Exception {
        assertTrue(pickRepository.findByCode(PICK_ART, 0L).isEmpty());
        mockMvc.perform(delete(API_PICK + "/{art}/{code}", PICK_ART, 0))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
