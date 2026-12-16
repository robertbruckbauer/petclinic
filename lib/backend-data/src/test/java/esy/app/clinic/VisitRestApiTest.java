package esy.app.clinic;

import esy.api.clinic.QVisit;
import esy.api.clinic.Visit;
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

import java.time.LocalDate;
import java.util.UUID;

import static esy.EndpointAware.API_PET;
import static esy.EndpointAware.API_VET;
import static esy.EndpointAware.API_VISIT;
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
class VisitRestApiTest {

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

    static final String VISIT_ID = "e1111111-1111-beef-dead-beefdeadbeef";
    static final String PET_ID = "c1111111-1111-beef-dead-beefdeadbeef";
    static final String OTHER_PET_ID = "c2222222-2222-beef-dead-beefdeadbeef";
    static final String VET_ID = "d1111111-1111-beef-dead-beefdeadbeef";
    static final String OTHER_VET_ID = "d2222222-2222-beef-dead-beefdeadbeef";
    static final String OWNER_ID = "b2222222-2222-beef-dead-beefdeadbeef";
    static final String OWNER_WITHOUT_PET_ID = "b3333333-3333-beef-dead-beefdeadbeef";
    static final String VET_WITHOUT_VISIT_ID = "d3333333-3333-beef-dead-beefdeadbeef";

    @Autowired
    private VisitRepository visitRepository;

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql"})
    void getApiVisitNoElement() throws Exception {
        assertEquals(0, visitRepository.count());
        mockMvc.perform(get(API_VISIT)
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
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisit() throws Exception {
        assertEquals(3, visitRepository.count());
        mockMvc.perform(get(API_VISIT)
                        .param("sort", "date,desc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].date")
                        .value("2021-04-22"))
                .andExpect(jsonPath("$.content[1].date")
                        .value("2021-04-21"))
                .andExpect(jsonPath("$.content[2].date")
                        .value("2021-04-20"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitById() throws Exception {
        assertEquals(3, visitRepository.count());
        final var entityId = UUID.fromString(VISIT_ID);
        assertTrue(visitRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_VISIT + "/{id}", entityId)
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
                .andExpect(jsonPath("$.date")
                        .value("2021-04-20"))
                .andExpect(jsonPath("$.time")
                        .value("09:30"))
                .andExpect(jsonPath("$.text")
                        .value("Vaccination"))
                .andExpect(jsonPath("$.billable")
                        .value(true))
                .andExpect(jsonPath("$.duration")
                        .value("PT30M"))
                .andExpect(jsonPath("$.petItem.value")
                        .value(PET_ID))
                .andExpect(jsonPath("$.petItem.text")
                        .value("Dog 'Odi'"))
                .andExpect(jsonPath("$.vetItem.value")
                        .value(VET_ID))
                .andExpect(jsonPath("$.vetItem.text")
                        .value("Alex Fleming"));
    }

    @Test
    void getApiVisitByIdNotFound() throws Exception {
        assertEquals(0, visitRepository.count());
        final var entityId = UUID.fromString(VISIT_ID);
        assertFalse(visitRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_VISIT + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitByOwner() throws Exception {
        assertEquals(3, visitRepository.count());
        mockMvc.perform(get(API_VISIT)
                        .queryParam("sort", "date,desc")
                        .queryParam("pet.owner.id", OWNER_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].date")
                        .value("2021-04-22"))
                .andExpect(jsonPath("$.content[1].date")
                        .value("2021-04-21"))
                .andExpect(jsonPath("$.content[2].date")
                        .value("2021-04-20"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitByOwnerEmpty() throws Exception {
        assertEquals(3, visitRepository.count());
        mockMvc.perform(get(API_VISIT)
                        .queryParam("pet.owner.id", OWNER_WITHOUT_PET_ID)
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
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitByPet() throws Exception {
        assertEquals(3, visitRepository.count());
        mockMvc.perform(get(API_VISIT)
                        .queryParam("sort", "date,desc")
                        .queryParam("pet.id", OTHER_PET_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].date")
                        .value("2021-04-22"))
                .andExpect(jsonPath("$.content[1].date")
                        .value("2021-04-21"))
                .andExpect(jsonPath("$.content[2]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitByVet() throws Exception {
        assertEquals(3, visitRepository.count());
        mockMvc.perform(get(API_VISIT)
                        .queryParam("vet.id", OTHER_VET_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].date")
                        .value("2021-04-21"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitByVetEmpty() throws Exception {
        assertEquals(3, visitRepository.count());
        mockMvc.perform(get(API_VISIT)
                        .queryParam("vet.id", VET_WITHOUT_VISIT_ID)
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
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitPet() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        assertTrue(visitRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_VISIT + "/{id}/pet", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id")
                        .value(PET_ID))
                .andExpect(jsonPath("$.name")
                        .value("Odi"));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void getApiVisitVet() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        assertTrue(visitRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_VISIT + "/{id}/vet", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id")
                        .value(VET_ID))
                .andExpect(jsonPath("$.name")
                        .value("Alex Fleming"));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql"})
    void postApiVisit() throws Exception {
        final var date = "2021-04-23";
        assertFalse(visitRepository.findOne(QVisit.visit.date.eq(LocalDate.parse(date))).isPresent());
        mockMvc.perform(post(API_VISIT)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setPath(QVisit.visit.pet, API_PET, PET_ID)
                                .setPath(QVisit.visit.vet, API_VET, VET_ID)
                                .setValue(QVisit.visit.date, date)
                                .setValue(QVisit.visit.text, "Lorem ipsum.")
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
                .andExpect(jsonPath("$.petItem.value")
                        .value(PET_ID))
                .andExpect(jsonPath("$.vetItem.value")
                        .value(VET_ID))
                .andExpect(jsonPath("$.date")
                        .value(date))
                .andExpect(jsonPath("$.text")
                        .value("Lorem ipsum."))
                .andExpect(jsonPath("$.billable")
                        .value(false));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql"})
    void putApiVisit() throws Exception {
        final var entityId = UUID.randomUUID();
        final var date = "2021-04-23";
        assertFalse(visitRepository.findById(entityId).isPresent());
        mockMvc.perform(put(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setPath(QVisit.visit.pet, API_PET, PET_ID)
                                .setPath(QVisit.visit.vet, API_VET, VET_ID)
                                .setValue(QVisit.visit.date, date)
                                .setValue(QVisit.visit.text, "Lorem ipsum.")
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
                .andExpect(jsonPath("$.petItem.value")
                        .value(PET_ID))
                .andExpect(jsonPath("$.petItem.text")
                        .value("Dog 'Odi'"))
                .andExpect(jsonPath("$.vetItem.value")
                        .value(VET_ID))
                .andExpect(jsonPath("$.vetItem.text")
                        .value("Alex Fleming"))
                .andExpect(jsonPath("$.date")
                        .value(date))
                .andExpect(jsonPath("$.text")
                        .value("Lorem ipsum."))
                .andExpect(jsonPath("$.billable")
                        .value(false));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void patchApiVisitDate() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        final var date = "2021-04-24";
        assertNotEquals(date, Visit.DATE_FORMATTER.format(visitRepository.findById(entityId).orElseThrow().getDate()));
        mockMvc.perform(patch(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setValue(QVisit.visit.date, date)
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
                .andExpect(jsonPath("$.date")
                        .value(date));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void patchApiVisitTime() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        final var time = "10:42";
        mockMvc.perform(patch(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setValue(QVisit.visit.time, time)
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
                .andExpect(jsonPath("$.time")
                        .value(time));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void patchApiVisitText() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        final var text = "At vero eos";
        assertNotEquals(text, visitRepository.findById(entityId).orElseThrow().getText());
        mockMvc.perform(patch(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setValue(QVisit.visit.text, text)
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
                .andExpect(jsonPath("$.text")
                        .value(text));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void patchApiVisitPet() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        assertNotEquals(UUID.fromString(OTHER_PET_ID), visitRepository.findById(entityId).orElseThrow().getPet().getId());
        mockMvc.perform(patch(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setPath(QVisit.visit.pet, API_PET, OTHER_PET_ID)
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
                .andExpect(jsonPath("$.petItem.value")
                        .value(OTHER_PET_ID))
                .andExpect(jsonPath("$.petItem.text")
                        .value("Cat 'Tom'"))
                .andExpect(jsonPath("$.vetItem.value")
                        .value(VET_ID));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void patchApiVisitVet() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        assertNotEquals(UUID.fromString(OTHER_VET_ID), visitRepository.findById(entityId).orElseThrow().getVet().getId());
        mockMvc.perform(patch(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setPath(QVisit.visit.vet, API_VET, OTHER_VET_ID)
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
                .andExpect(jsonPath("$.petItem.value")
                        .value(PET_ID))
                .andExpect(jsonPath("$.vetItem.value")
                        .value(OTHER_VET_ID))
                .andExpect(jsonPath("$.vetItem.text")
                        .value("Phillip Dick"));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void patchApiVisitBillable() throws Exception {
        final var entityId = UUID.fromString("e2222222-2222-beef-dead-beefdeadbeef");
        assertFalse(visitRepository.findById(entityId).orElseThrow().isBillable());
        mockMvc.perform(patch(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setValue(QVisit.visit.billable, true)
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
                .andExpect(jsonPath("$.billable")
                        .value(true));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void patchApiVisitDuration() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        final var duration = "PT45S";
        mockMvc.perform(patch(API_VISIT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Visit.class)
                                .setValue(QVisit.visit.duration, duration)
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
                .andExpect(jsonPath("$.duration")
                        .value(duration));
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void deleteApiVisit() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        assertTrue(visitRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_VISIT + "/{id}", entityId)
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
    void deleteApiVisitNotFound() throws Exception {
        final var entityId = UUID.fromString(VISIT_ID);
        assertFalse(visitRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_VISIT + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
