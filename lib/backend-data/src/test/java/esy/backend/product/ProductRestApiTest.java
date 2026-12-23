package esy.backend.product;

import esy.backend.sale.SaleRepository;
import esy.api.product.Product;
import esy.api.product.QProduct;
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

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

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
class ProductRestApiTest {

    static final String SALE_ID = "26100ce6-a001-7783-7705-e8b7dd5a5258";
    static final String SALE_OTHER_ID = "26100ce6-b001-7783-7705-e8b7dd5a5258";
    static final String PRODUCT_ID = "44f0bd1e-a001-b9af-4905-95e838238ba7";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SaleRepository saleRepository;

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

    private void assertPriceTotal(final String saleId, final String expected) {
        final var sale = saleRepository.findById(UUID.fromString(saleId)).orElseThrow();
        assertEquals(0, new BigDecimal(expected).compareTo(sale.getPriceTotal().getValue()));
    }

    private static Map<String, Object> eur(final String value) {
        return Map.of("value", value, "currency", "EUR");
    }

    @Test
    void getApiProductNoElement() throws Exception {
        assertEquals(0, productRepository.count());
        mockMvc.perform(get(API_PRODUCT)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.content[0]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void getApiProduct() throws Exception {
        assertEquals(3, productRepository.count());
        mockMvc.perform(get(API_PRODUCT)
                        .param("sort", "externalId,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.content[0].externalId")
                        .value("PROD-A1"))
                .andExpect(jsonPath("$.content[1].externalId")
                        .value("PROD-A2"))
                .andExpect(jsonPath("$.content[2].externalId")
                        .value("PROD-B1"))
                .andExpect(jsonPath("$.content[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void getApiProductById() throws Exception {
        final var entityId = UUID.fromString(PRODUCT_ID);
        mockMvc.perform(get(API_PRODUCT + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()))
                .andExpect(jsonPath("$.rank")
                        .value(0))
                .andExpect(jsonPath("$.amount")
                        .value(1))
                .andExpect(jsonPath("$.price.value")
                        .value(10.00))
                .andExpect(jsonPath("$.price.currency")
                        .value("EUR"))
                .andExpect(jsonPath("$.priceLocal.currency")
                        .value("EUR"))
                .andExpect(jsonPath("$.externalId")
                        .value("PROD-A1"));
    }

    @Test
    void getApiProductByIdNotFound() throws Exception {
        mockMvc.perform(get(API_PRODUCT + "/{id}", PRODUCT_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void getApiProductSale() throws Exception {
        mockMvc.perform(get(API_PRODUCT + "/{id}/sale", PRODUCT_ID)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(SALE_ID));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void postApiProductRecalculatesSalePriceTotal() throws Exception {
        assertPriceTotal(SALE_ID, "20.00");
        mockMvc.perform(post(API_PRODUCT)
                        .content(JsonJpaBuilder.of(Product.class)
                                .setPath(QProduct.product.sale, API_SALE, SALE_ID)
                                .setValue(QProduct.product.rank, 2)
                                .setValue(QProduct.product.amount, 2)
                                .setValue(QProduct.product.price, eur("4.00"))
                                .setValue(QProduct.product.priceLocal, eur("4.00"))
                                .setValue(QProduct.product.externalId, "PROD-X")
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isCreated())
                .andExpect(header()
                        .string("ETag", "\"0\""))
                .andExpect(jsonPath("$.id")
                        .isNotEmpty())
                .andExpect(jsonPath("$.externalId")
                        .value("PROD-X"));
        assertPriceTotal(SALE_ID, "28.00");
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void postApiProductNonPositiveAmount() throws Exception {
        mockMvc.perform(post(API_PRODUCT)
                        .content(JsonJpaBuilder.of(Product.class)
                                .setPath(QProduct.product.sale, API_SALE, SALE_ID)
                                .setValue(QProduct.product.rank, 0)
                                .setValue(QProduct.product.amount, 0)
                                .setValue(QProduct.product.price, eur("4.00"))
                                .setValue(QProduct.product.priceLocal, eur("4.00"))
                                .setValue(QProduct.product.externalId, "PROD-X")
                                .writeJson())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isBadRequest());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void patchApiProductPriceRecalculatesSalePriceTotal() throws Exception {
        final var entityId = UUID.fromString(PRODUCT_ID);
        mockMvc.perform(patch(API_PRODUCT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Product.class)
                                .setValue(QProduct.product.price, eur("12.00"))
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.price.value")
                        .value(12.00));
        assertPriceTotal(SALE_ID, "22.00");
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void patchApiProductAmountRecalculatesSalePriceTotal() throws Exception {
        final var entityId = UUID.fromString(PRODUCT_ID);
        mockMvc.perform(patch(API_PRODUCT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Product.class)
                                .setValue(QProduct.product.amount, 3)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.amount")
                        .value(3));
        assertPriceTotal(SALE_ID, "40.00");
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void patchApiProductPriceLocalKeepsSalePriceTotal() throws Exception {
        final var entityId = UUID.fromString(PRODUCT_ID);
        mockMvc.perform(patch(API_PRODUCT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Product.class)
                                .setValue(QProduct.product.priceLocal, Map.of("value", "99.00", "currency", "CHF"))
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.priceLocal.value")
                        .value(99.00))
                .andExpect(jsonPath("$.priceLocal.currency")
                        .value("CHF"));
        assertPriceTotal(SALE_ID, "20.00");
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void patchApiProductSaleRecalculatesSalePriceTotal() throws Exception {
        final var entityId = UUID.fromString(PRODUCT_ID);
        mockMvc.perform(patch(API_PRODUCT + "/{id}", entityId)
                        .content(JsonJpaBuilder.of(Product.class)
                                .setPath(QProduct.product.sale, API_SALE, SALE_OTHER_ID)
                                .writeJson())
                        .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk());
        assertPriceTotal(SALE_OTHER_ID, "32.50");
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void deleteApiProductRecalculatesSalePriceTotal() throws Exception {
        final var entityId = UUID.fromString(PRODUCT_ID);
        mockMvc.perform(delete(API_PRODUCT + "/{id}", entityId)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.id")
                        .value(entityId.toString()));
        assertPriceTotal(SALE_ID, "10.00");
    }

    @Test
    void deleteApiProductNotFound() throws Exception {
        mockMvc.perform(delete(API_PRODUCT + "/{id}", PRODUCT_ID))
                .andDo(print())
                .andExpect(status()
                        .isNotFound());
    }
}
