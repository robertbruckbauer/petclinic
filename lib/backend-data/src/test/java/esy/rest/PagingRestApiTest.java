package esy.rest;

import esy.app.contact.ContactRepository;
import esy.spring.RestApiTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static esy.EndpointAware.API_CONTACT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("feature")
@RestApiTest
class PagingRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactRepository contactRepository;

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactPage0Size1() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
                        .param("size", "1")
                        .param("page", "0")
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
                        .doesNotExist())
                .andExpect(jsonPath("$.page.size")
                        .value(1))
                .andExpect(jsonPath("$.page.number")
                        .value(0))
                .andExpect(jsonPath("$.page.totalElements")
                        .value(3))
                .andExpect(jsonPath("$.page.totalPages")
                        .value(3));
    }

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactPage1Size1() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
                        .param("size", "1")
                        .param("page", "1")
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
                        .value("Mia Musterfrau"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist())
                .andExpect(jsonPath("$.page.size")
                        .value(1))
                .andExpect(jsonPath("$.page.number")
                        .value(1))
                .andExpect(jsonPath("$.page.totalElements")
                        .value(3))
                .andExpect(jsonPath("$.page.totalPages")
                        .value(3));
    }

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactPage2Size1() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
                        .param("size", "1")
                        .param("page", "2")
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
                        .value("Tom Bombadil"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist())
                .andExpect(jsonPath("$.page.size")
                        .value(1))
                .andExpect(jsonPath("$.page.number")
                        .value(2))
                .andExpect(jsonPath("$.page.totalElements")
                        .value(3))
                .andExpect(jsonPath("$.page.totalPages")
                        .value(3));
    }

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactPageOutOfRange() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
                        .param("size", "1")
                        .param("page", "99")
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0]")
                        .doesNotExist())
                .andExpect(jsonPath("$.page.size")
                        .value(1))
                .andExpect(jsonPath("$.page.number")
                        .value(99))
                .andExpect(jsonPath("$.page.totalElements")
                        .value(3))
                .andExpect(jsonPath("$.page.totalPages")
                        .value(3))
                .andExpect(jsonPath("$.links[?(@.rel=='first')].href")
                        .exists())
                .andExpect(jsonPath("$.links[?(@.rel=='last')].href")
                        .exists());
    }

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactPage0Size1SortNameDesc() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
                        .param("size", "1")
                        .param("page", "0")
                        .param("sort", "name,desc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].name")
                        .value("Tom Bombadil"))
                .andExpect(jsonPath("$.content[1]")
                        .doesNotExist())
                .andExpect(jsonPath("$.page.size")
                        .value(1))
                .andExpect(jsonPath("$.page.number")
                        .value(0))
                .andExpect(jsonPath("$.page.totalElements")
                        .value(3))
                .andExpect(jsonPath("$.page.totalPages")
                        .value(3));
    }
}
