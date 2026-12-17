package esy.rest;

import esy.app.contact.ContactRepository;
import esy.spring.RestApiTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.stream.Stream;

import static esy.EndpointAware.API_CONTACT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("feature")
@RestApiTest
class FilteringRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactRepository contactRepository;

    static Stream<Arguments> getApiContactFilterByProperty() {
        return Stream.of(
                Arguments.of("name", "Mia Musterfrau", List.of("Mia Musterfrau")),
                Arguments.of("title", "Mag.", List.of("Mia Musterfrau")),
                Arguments.of("title", "Dr.", List.of("Max Mustermann")));
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/contact.sql")
    void getApiContactFilterByProperty(final String property, final String value, final List<String> allExpectedName) throws Exception {
        assertEquals(3, contactRepository.count());
        final var resultActions = mockMvc.perform(get(API_CONTACT)
                        .param(property, value)
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content.length()")
                        .value(allExpectedName.size()));
        for (var i = 0; i < allExpectedName.size(); i++) {
            resultActions.andExpect(jsonPath("$.content[" + i + "].name")
                    .value(allExpectedName.get(i)));
        }
        resultActions.andExpect(jsonPath("$.content[" + allExpectedName.size() + "]")
                .doesNotExist());
    }

    /**
     * Nested QueryDSL filter params (e.g. {@code address.street}) are honoured by the Spring Data REST version in use.
     * String values bind with {@code eq} or, when containing {@code %}, with {@code like} (ignore case).
     */
    static Stream<Arguments> getApiContactFilterByNestedProperty() {
        return Stream.of(
                Arguments.of("address.street", "Haupt%", List.of("Max Mustermann")),
                Arguments.of("address.zip", "1010", List.of("Mia Musterfrau")),
                Arguments.of("address.city", "Hobbiton", List.of("Tom Bombadil")),
                Arguments.of("address.country", "SH", List.of("Tom Bombadil")),
                Arguments.of("address.country", "AT", List.of("Max Mustermann", "Mia Musterfrau")));
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/contact.sql")
    void getApiContactFilterByNestedProperty(final String property, final String value, final List<String> allExpectedName) throws Exception {
        assertEquals(3, contactRepository.count());
        final var resultActions = mockMvc.perform(get(API_CONTACT)
                        .param(property, value)
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content.length()")
                        .value(allExpectedName.size()));
        for (var i = 0; i < allExpectedName.size(); i++) {
            resultActions.andExpect(jsonPath("$.content[" + i + "].name")
                    .value(allExpectedName.get(i)));
        }
        resultActions.andExpect(jsonPath("$.content[" + allExpectedName.size() + "]")
                .doesNotExist());
    }

    /**
     * Empty QueryDSL filter values (e.g. {@code title=}) are skipped by Spring Data
     * {@code QuerydslPredicateBuilder.isSingleElementCollectionWithEmptyItem} before any binder runs, so the
     * collection is unfiltered. That is not the same as {@code IS NULL}: Tom’s missing title never matches via
     * {@code ?title=}.
     */
    @Test
    @Sql("/sql/contact.sql")
    void getApiContactFilterByEmptyTitleUnsupported() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
                        .param("title", "")
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content.length()")
                        .value(3));
    }

    static Stream<Arguments> getApiContactFilterStringEqOrLikeIgnoreCase() {
        return Stream.of(
                Arguments.of("max mustermann", List.of("Max Mustermann")),
                Arguments.of("Max%", List.of("Max Mustermann")),
                Arguments.of("%frau", List.of("Mia Musterfrau")),
                Arguments.of("M%mann", List.of("Max Mustermann")),
                Arguments.of("max%", List.of("Max Mustermann")),
                Arguments.of("%Bomb%", List.of("Tom Bombadil")),
                Arguments.of("muster", List.of()),
                Arguments.of("Bomb", List.of()),
                Arguments.of("Nobody", List.of()),
                Arguments.of("X%", List.of()));
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/contact.sql")
    void getApiContactFilterStringEqOrLikeIgnoreCase(final String value, final List<String> allExpectedName) throws Exception {
        assertEquals(3, contactRepository.count());
        final var resultActions = mockMvc.perform(get(API_CONTACT)
                        .param("name", value)
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content.length()")
                        .value(allExpectedName.size()));
        for (var i = 0; i < allExpectedName.size(); i++) {
            resultActions.andExpect(jsonPath("$.content[" + i + "].name")
                    .value(allExpectedName.get(i)));
        }
        resultActions.andExpect(jsonPath("$.content[" + allExpectedName.size() + "]")
                .doesNotExist());
    }

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactFilterCombinedNameAndTitle() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
                        .param("name", "Max Mustermann")
                        .param("title", "Dr.")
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
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist());
    }
}
