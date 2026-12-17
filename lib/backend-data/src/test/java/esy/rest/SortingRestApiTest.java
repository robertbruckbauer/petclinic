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
class SortingRestApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ContactRepository contactRepository;

    @Test
    @Sql("/sql/contact.sql")
    void getApiContactSortNameAsc() throws Exception {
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
    void getApiContactSortNameDesc() throws Exception {
        assertEquals(3, contactRepository.count());
        mockMvc.perform(get(API_CONTACT)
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
                .andExpect(jsonPath("$.content[1].name")
                        .value("Mia Musterfrau"))
                .andExpect(jsonPath("$.content[2].name")
                        .value("Max Mustermann"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }
}
