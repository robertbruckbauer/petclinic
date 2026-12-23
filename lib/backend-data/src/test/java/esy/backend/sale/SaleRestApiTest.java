package esy.backend.sale;

import esy.backend.invoice.InvoiceRepository;
import esy.backend.product.ProductRepository;
import esy.api.sale.QSale;
import esy.api.sale.Sale;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static esy.backend.EndpointAware.API_CONTACT;
import static esy.backend.EndpointAware.API_LOCATION;
import static esy.backend.EndpointAware.API_PRODUCT;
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
class SaleRestApiTest {

    static final String SALE_ID = "26100ce6-a001-7783-7705-e8b7dd5a5258";
    static final String CUSTOMER_ID = "22b57b9d-a001-1e47-555c-486f8862d91f";
    static final String CUSTOMER_OTHER_ID = "22b57b9d-b001-1e47-555c-486f8862d91f";
    static final String LOCATION_ID = "a2c32479-a001-06e4-161d-9a0e2228173b";
    static final String LOCATION_OTHER_ID = "a2c32479-b001-06e4-161d-9a0e2228173b";
    static final String PRODUCT_A1_ID = "44f0bd1e-a001-b9af-4905-95e838238ba7";
    static final String INVOICE_ID = "a644f721-a001-e347-16db-0ad486f7d597";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductRepository productRepository;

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
    void getApiSaleNoElement() throws Exception {
        assertEquals(0, saleRepository.count());
        mockMvc.perform(get(API_SALE)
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
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void getApiSale() throws Exception {
        assertEquals(3, saleRepository.count());
        mockMvc.perform(get(API_SALE)
                        .param("sort", "externalId,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(content()
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.content")
                        .isArray())
                .andExpect(jsonPath("$.content[0].externalId")
                        .value("A1"))
                .andExpect(jsonPath("$.content[1].externalId")
                        .value("B2"))
                .andExpect(jsonPath("$.content[2].externalId")
                        .value("C3"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void getApiSaleById() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        assertTrue(saleRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_SALE + "/{id}", entityId)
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
                .andExpect(jsonPath("$.externalId")
                        .value("A1"))
                .andExpect(jsonPath("$.cancelled")
                        .value(false))
                .andExpect(jsonPath("$.priceTotal.value")
                        .value(20.00))
                .andExpect(jsonPath("$.priceTotal.currency")
                        .value("EUR"))
                .andExpect(jsonPath("$.allLabel[0]")
                        .value("retail"))
                .andExpect(jsonPath("$.allLabel[1]")
                        .value("vip"))
                .andExpect(jsonPath("$.allOption[0].key")
                        .value("color"))
                .andExpect(jsonPath("$.allOption[0].value")
                        .value("red"));
    }

    @Test
    void getApiSaleByIdNotFound() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        assertFalse(saleRepository.findById(entityId).isPresent());
        mockMvc.perform(get(API_SALE + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void getApiSaleCustomer() throws Exception {
        mockMvc.perform(get(API_SALE + "/{id}/customer", SALE_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(CUSTOMER_ID));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void getApiSalePointOfSale() throws Exception {
        mockMvc.perform(get(API_SALE + "/{id}/pointOfSale", SALE_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(LOCATION_ID));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void getApiSaleInvoice() throws Exception {
        mockMvc.perform(get(API_SALE + "/{id}/invoice", SALE_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(INVOICE_ID));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void putApiSaleKeepsInvoice() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(put(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, "A1")
                                .setPath(QSale.sale.customer, API_CONTACT, CUSTOMER_ID)
                                .setPath(QSale.sale.pointOfSale, API_LOCATION, LOCATION_ID)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertEquals(2, invoiceRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void patchApiSaleKeepsInvoice() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, "SALE-Z")
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertEquals(2, invoiceRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void deleteApiSaleWithInvoiceRemovesInvoice() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(delete(API_SALE + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertEquals(1, invoiceRepository.count());
    }
    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void postApiSale() throws Exception {
        final var externalId = "SALE-X";
        assertFalse(saleRepository.findOne(QSale.sale.externalId.eq(externalId)).isPresent());
        mockMvc.perform(post(API_SALE)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, externalId)
                                .setPath(QSale.sale.customer, API_CONTACT, CUSTOMER_ID)
                                .setPath(QSale.sale.pointOfSale, API_LOCATION, LOCATION_ID)
                                .setArray(QSale.sale.allLabel, "vip")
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
                .andExpect(jsonPath("$.externalId")
                        .value(externalId))
                .andExpect(jsonPath("$.cancelled")
                        .value(false))
                .andExpect(jsonPath("$.priceTotal.value")
                        .value(0.00))
                .andExpect(jsonPath("$.priceTotal.currency")
                        .value("EUR"))
                .andExpect(jsonPath("$.allLabel[0]")
                        .value("vip"));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void postApiSaleIgnoresPriceTotal() throws Exception {
        mockMvc.perform(post(API_SALE)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, "SALE-X")
                                .setPath(QSale.sale.customer, API_CONTACT, CUSTOMER_ID)
                                .setPath(QSale.sale.pointOfSale, API_LOCATION, LOCATION_ID)
                                .setValue(QSale.sale.priceTotal, Map.of("value", 99.00, "currency", "EUR"))
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(jsonPath("$.priceTotal.value")
                        .value(0.00));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void postApiSaleBlankExternalId() throws Exception {
        mockMvc.perform(post(API_SALE)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, "")
                                .setPath(QSale.sale.customer, API_CONTACT, CUSTOMER_ID)
                                .setPath(QSale.sale.pointOfSale, API_LOCATION, LOCATION_ID)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isBadRequest());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void putApiSale() throws Exception {
        final var entityId = UUID.randomUUID();
        final var externalId = "SALE-X";
        assertFalse(saleRepository.findOne(QSale.sale.externalId.eq(externalId)).isPresent());
        mockMvc.perform(put(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, externalId)
                                .setPath(QSale.sale.customer, API_CONTACT, CUSTOMER_ID)
                                .setPath(QSale.sale.pointOfSale, API_LOCATION, LOCATION_ID)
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
                .andExpect(jsonPath("$.externalId")
                        .value(externalId));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void putApiSaleKeepsAllProduct() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(put(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, "A1")
                                .setPath(QSale.sale.customer, API_CONTACT, CUSTOMER_ID)
                                .setPath(QSale.sale.pointOfSale, API_LOCATION, LOCATION_ID)
                                .setArray(QSale.sale.allProduct, API_PRODUCT + "/" + PRODUCT_A1_ID)
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.priceTotal.value")
                        .value(20.00));
        assertEquals(3, productRepository.count());
    }
    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void patchApiSaleAllProductRecalculatesPriceTotal() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setArray(QSale.sale.allProduct, API_PRODUCT + "/" + PRODUCT_A1_ID)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.priceTotal.value")
                        .value(10.00));
        assertEquals(2, productRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void patchApiSaleAllProductEmptyResetsPriceTotal() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.allProduct, List.of())
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.priceTotal.value")
                        .value(0.00));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void patchApiSaleExternalId() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        final var externalId = "SALE-Z";
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.externalId, externalId)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.externalId")
                        .value(externalId));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void patchApiSaleCancelled() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setValue(QSale.sale.cancelled, true)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.cancelled")
                        .value(true));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void patchApiSaleAllLabel() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setArray(QSale.sale.allLabel, "z", "b")
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allLabel[0]")
                        .value("b"))
                .andExpect(jsonPath("$.allLabel[1]")
                        .value("z"))
                .andExpect(jsonPath("$.allLabel[2]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void patchApiSaleAllOption() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setArray(QSale.sale.allOption, Map.of("key", "mode", "value", "fast"))
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allOption[0].key")
                        .value("mode"))
                .andExpect(jsonPath("$.allOption[0].value")
                        .value("fast"))
                .andExpect(jsonPath("$.allOption[1]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void patchApiSaleCustomer() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        assertNotEquals(UUID.fromString(CUSTOMER_OTHER_ID), saleRepository.findById(entityId).orElseThrow().getCustomer().getId());
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setPath(QSale.sale.customer, API_CONTACT, CUSTOMER_OTHER_ID)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertEquals(UUID.fromString(CUSTOMER_OTHER_ID), saleRepository.findById(entityId).orElseThrow().getCustomer().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void patchApiSalePointOfSale() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        assertNotEquals(UUID.fromString(LOCATION_OTHER_ID), saleRepository.findById(entityId).orElseThrow().getPointOfSale().getId());
        mockMvc.perform(patch(API_SALE + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Sale.class)
                                .setPath(QSale.sale.pointOfSale, API_LOCATION, LOCATION_OTHER_ID)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertEquals(UUID.fromString(LOCATION_OTHER_ID), saleRepository.findById(entityId).orElseThrow().getPointOfSale().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void deleteApiSale() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        assertTrue(saleRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_SALE + "/{id}", entityId)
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
    void deleteApiSaleNotFound() throws Exception {
        final var entityId = UUID.fromString(SALE_ID);
        assertFalse(saleRepository.findById(entityId).isPresent());
        mockMvc.perform(delete(API_SALE + "/{id}", entityId))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
