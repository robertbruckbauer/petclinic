package esy.backend.invoice;

import esy.api.invoice.Invoice;
import esy.api.invoice.QInvoice;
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
import static esy.backend.EndpointAware.API_INVOICE;
import static esy.backend.EndpointAware.API_SALE;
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
class InvoiceRestApiTest {

    static final String INVOICE_ID = "a644f721-a001-e347-16db-0ad486f7d597";
    static final String SALE_ID = "26100ce6-a001-7783-7705-e8b7dd5a5258";
    static final String SALE_EMPTY_ID = "26100ce6-c001-7783-7705-e8b7dd5a5258";
    static final String RECIPIENT_ID = "22b57b9d-a001-1e47-555c-486f8862d91f";
    static final String RECIPIENT_OTHER_ID = "22b57b9d-b001-1e47-555c-486f8862d91f";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InvoiceRepository invoiceRepository;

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
    void getApiInvoiceNoElement() throws Exception {
        assertEquals(0, invoiceRepository.count());
        mockMvc.perform(get(API_INVOICE)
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
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void getApiInvoice() throws Exception {
        assertEquals(2, invoiceRepository.count());
        mockMvc.perform(get(API_INVOICE)
                        .param("sort", "title,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].title")
                        .value("2026-0001"))
                .andExpect(jsonPath("$.content[1].title")
                        .value("2026-0002"))
                .andExpect(jsonPath("$.content[2]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void getApiInvoiceById() throws Exception {
        final var entityId = UUID.fromString(INVOICE_ID);
        assertTrue(invoiceRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_INVOICE + "/{id}", entityId)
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
                        .value("2026-0001"))
                .andExpect(jsonPath("$.sale")
                        .doesNotExist())
                .andExpect(jsonPath("$.recipient")
                        .doesNotExist());
    }

    @Test
    void getApiInvoiceByIdNotFound() throws Exception {
        final var entityId = UUID.fromString(INVOICE_ID);
        assertFalse(invoiceRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_INVOICE + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void getApiInvoiceSale() throws Exception {
        mockMvc.perform(get(API_INVOICE + "/{id}/sale", INVOICE_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(SALE_ID));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void getApiInvoiceRecipient() throws Exception {
        mockMvc.perform(get(API_INVOICE + "/{id}/recipient", INVOICE_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(RECIPIENT_ID));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void postApiInvoice() throws Exception {
        final var title = "2026-0003";
        assertFalse(invoiceRepository.findOne(QInvoice.invoice.title.eq(title)).isPresent());
        mockMvc.perform(post(API_INVOICE)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setValue(QInvoice.invoice.title, title)
                                .setPath(QInvoice.invoice.sale, API_SALE, SALE_ID)
                                .setPath(QInvoice.invoice.recipient, API_CONTACT, RECIPIENT_ID)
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
                .andExpect(jsonPath("$.title")
                        .value(title));
        assertTrue(invoiceRepository.findOne(QInvoice.invoice.title.eq(title)).isPresent());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void postApiInvoiceSaleAlreadyInvoiced() throws Exception {
        mockMvc.perform(post(API_INVOICE)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setValue(QInvoice.invoice.title, "2026-0003")
                                .setPath(QInvoice.invoice.sale, API_SALE, SALE_ID)
                                .setPath(QInvoice.invoice.recipient, API_CONTACT, RECIPIENT_ID)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isConflict());
        assertEquals(2, invoiceRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void postApiInvoiceBlankTitle() throws Exception {
        mockMvc.perform(post(API_INVOICE)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setValue(QInvoice.invoice.title, " ")
                                .setPath(QInvoice.invoice.sale, API_SALE, SALE_ID)
                                .setPath(QInvoice.invoice.recipient, API_CONTACT, RECIPIENT_ID)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isBadRequest());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void putApiInvoice() throws Exception {
        final var entityId = UUID.randomUUID();
        final var title = "2026-0003";
        mockMvc.perform(put(API_INVOICE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setValue(QInvoice.invoice.title, title)
                                .setPath(QInvoice.invoice.sale, API_SALE, SALE_ID)
                                .setPath(QInvoice.invoice.recipient, API_CONTACT, RECIPIENT_ID)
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
                .andExpect(jsonPath("$.title")
                        .value(title));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void putApiInvoiceSaleAlreadyInvoiced() throws Exception {
        mockMvc.perform(put(API_INVOICE + "/{id}", UUID.randomUUID())
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setValue(QInvoice.invoice.title, "2026-0003")
                                .setPath(QInvoice.invoice.sale, API_SALE, SALE_ID)
                                .setPath(QInvoice.invoice.recipient, API_CONTACT, RECIPIENT_ID)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isConflict());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void patchApiInvoiceTitle() throws Exception {
        final var entityId = UUID.fromString(INVOICE_ID);
        final var title = "2026-0099";
        mockMvc.perform(patch(API_INVOICE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setValue(QInvoice.invoice.title, title)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.title")
                        .value(title));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void patchApiInvoiceSale() throws Exception {
        final var entityId = UUID.fromString(INVOICE_ID);
        assertEquals(UUID.fromString(SALE_ID), invoiceRepository.findById(entityId).orElseThrow().getSale().getId());
        mockMvc.perform(patch(API_INVOICE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setPath(QInvoice.invoice.sale, API_SALE, SALE_EMPTY_ID)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertEquals(UUID.fromString(SALE_EMPTY_ID), invoiceRepository.findById(entityId).orElseThrow().getSale().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void patchApiInvoiceSaleAlreadyInvoiced() throws Exception {
        mockMvc.perform(patch(API_INVOICE + "/{id}", INVOICE_ID)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setPath(QInvoice.invoice.sale, API_SALE, "26100ce6-b001-7783-7705-e8b7dd5a5258")
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isConflict());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void patchApiInvoiceRecipient() throws Exception {
        final var entityId = UUID.fromString(INVOICE_ID);
        assertNotEquals(UUID.fromString(RECIPIENT_OTHER_ID), invoiceRepository.findById(entityId).orElseThrow().getRecipient().getId());
        mockMvc.perform(patch(API_INVOICE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Invoice.class)
                                .setPath(QInvoice.invoice.recipient, API_CONTACT, RECIPIENT_OTHER_ID)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertEquals(UUID.fromString(RECIPIENT_OTHER_ID), invoiceRepository.findById(entityId).orElseThrow().getRecipient().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void deleteApiInvoice() throws Exception {
        final var entityId = UUID.fromString(INVOICE_ID);
        assertTrue(invoiceRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_INVOICE + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()));
        assertFalse(invoiceRepository.findById(entityId).isPresent());
    }

    @Test
    void deleteApiInvoiceNotFound() throws Exception {
        final var entityId = UUID.fromString(INVOICE_ID);
        assertFalse(invoiceRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_INVOICE + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
