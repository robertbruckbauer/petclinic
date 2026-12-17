package esy.app.sale;

import esy.app.product.ProductRepository;
import esy.app.contact.ContactRepository;
import esy.app.location.LocationRepository;
import esy.api.product.Product;
import esy.api.sale.QSale;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

@GraphqlTest
class SaleGraphqlTest {

    static final String SALE_ID = "26100ce6-a001-7783-7705-e8b7dd5a5258";
    static final String CUSTOMER_ID = "22b57b9d-a001-1e47-555c-486f8862d91f";
    static final String LOCATION_ID = "a2c32479-a001-06e4-161d-9a0e2228173b";

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void queryCountSale() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("countSale")
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("countSale")
                .hasValue()
                .entity(Integer.class)
                .isEqualTo(3);
        assertEquals(3, saleRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void querySaleById() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("saleById")
                        .setArgument("id", UUID.fromString(SALE_ID))
                        .addField(QSale.sale.id)
                        .addField(QSale.sale.externalId)
                        .addField(QSale.sale.cancelled)
                        .addField(QSale.sale.priceTotal, price -> price
                                .addField("value")
                                .addField("currency"))
                        .addField(QSale.sale.allLabel)
                        .addField(QSale.sale.allOption, option -> option
                                .addField("key")
                                .addField("value"))
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("saleById.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(SALE_ID);
        data.path("saleById.externalId")
                .hasValue()
                .entity(String.class)
                .isEqualTo("A1");
        data.path("saleById.cancelled")
                .hasValue()
                .entity(Boolean.class)
                .isEqualTo(false);
        data.path("saleById.priceTotal.value")
                .hasValue()
                .entity(BigDecimal.class)
                .satisfies(value -> assertEquals(0, new BigDecimal("20.00").compareTo(value)));
        data.path("saleById.priceTotal.currency")
                .hasValue()
                .entity(String.class)
                .isEqualTo("EUR");
        data.path("saleById.allLabel")
                .entityList(String.class)
                .containsExactly("retail", "vip");
        data.path("saleById.allOption[0].key")
                .hasValue()
                .entity(String.class)
                .isEqualTo("color");
        data.path("saleById.allOption[0].value")
                .hasValue()
                .entity(String.class)
                .isEqualTo("red");
    }

    @Test
    void querySaleByIdNotFound() {
        assertEquals(0, saleRepository.count());
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("saleById")
                        .setArgument("id", UUID.fromString(SALE_ID))
                        .addField(QSale.sale.externalId)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("saleById")
                .valueIsNull();
    }

    @Test
    void mutationCreateSale() {
        final var data = graphQlTester.document(createSale(
                        "SALE-X",
                        customer -> customer
                                .setValue("name", "Max Mustermann")
                                .setValue("title", "Dr.")
                                .setValue("address", "Hauptstrasse 1|5020|Salzburg|AT"),
                        pointOfSale -> pointOfSale
                                .setValue("externalId", "POS-X"),
                        product -> product
                                .setValue("externalId", "PROD-1")
                                .setValue("amount", 2)
                                .setValue("price", new BigDecimal("10.00")),
                        product -> product
                                .setValue("externalId", "PROD-2")
                                .setValue("price", new BigDecimal("5.50"))))
                .execute();
        assertNotNull(data);
        data.path("createSale.sale.externalId")
                .hasValue()
                .entity(String.class)
                .isEqualTo("SALE-X");
        data.path("createSale.sale.priceTotal.value")
                .hasValue()
                .entity(BigDecimal.class)
                .satisfies(value -> assertEquals(0, new BigDecimal("25.50").compareTo(value)));
        data.path("createSale.sale.priceTotal.currency")
                .hasValue()
                .entity(String.class)
                .isEqualTo("EUR");
        data.path("createSale.customer.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Max Mustermann");
        data.path("createSale.pointOfSale.externalId")
                .hasValue()
                .entity(String.class)
                .isEqualTo("POS-X");
        assertEquals(1, saleRepository.count());
        assertEquals(1, contactRepository.count());
        assertEquals(1, locationRepository.count());
        final var allProduct = productRepository.findAll().stream()
                .sorted(Comparator.comparingInt(Product::getRank))
                .toList();
        assertEquals(2, allProduct.size());
        assertEquals("PROD-1", allProduct.get(0).getExternalId());
        assertEquals(0, allProduct.get(0).getRank());
        assertEquals(2, allProduct.get(0).getAmount());
        assertEquals(0, new BigDecimal("10.00").compareTo(allProduct.get(0).getPrice().getValue()));
        assertEquals(0, new BigDecimal("10.00").compareTo(allProduct.get(0).getPriceLocal().getValue()));
        assertEquals("PROD-2", allProduct.get(1).getExternalId());
        assertEquals(1, allProduct.get(1).getRank());
        assertEquals(1, allProduct.get(1).getAmount());
    }

    @Test
    void mutationCreateSaleWithoutProduct() {
        final var data = graphQlTester.document(createSale(
                        "SALE-X",
                        customer -> customer.setValue("name", "Max Mustermann"),
                        pointOfSale -> pointOfSale.setValue("externalId", "POS-X")))
                .execute();
        assertNotNull(data);
        data.path("createSale.sale.priceTotal.value")
                .hasValue()
                .entity(BigDecimal.class)
                .satisfies(value -> assertEquals(0, BigDecimal.ZERO.compareTo(value)));
        assertEquals(0, productRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void mutationCreateSaleExistingCustomerAndPointOfSale() {
        final var data = graphQlTester.document(createSale(
                        "SALE-X",
                        customer -> customer
                                .setValue("id", UUID.fromString(CUSTOMER_ID))
                                .setValue("name", "Ignored"),
                        pointOfSale -> pointOfSale
                                .setValue("id", UUID.fromString(LOCATION_ID)),
                        product -> product
                                .setValue("externalId", "PROD-1")
                                .setValue("price", new BigDecimal("3.00"))))
                .execute();
        assertNotNull(data);
        data.path("createSale.customer.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(CUSTOMER_ID);
        data.path("createSale.customer.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Max Mustermann");
        data.path("createSale.pointOfSale.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(LOCATION_ID);
        assertEquals(3, contactRepository.count());
        assertEquals(3, locationRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void mutationCreateSaleDuplicateExternalId() {
        assertCreateSaleFails(createSale(
                "A1",
                customer -> customer.setValue("name", "Max Mustermann"),
                pointOfSale -> pointOfSale.setValue("externalId", "POS-X")));
    }

    @Test
    void mutationCreateSaleUnknownCustomer() {
        assertCreateSaleFails(createSale(
                "SALE-X",
                customer -> customer.setValue("id", UUID.randomUUID()),
                pointOfSale -> pointOfSale.setValue("externalId", "POS-X")));
    }

    @Test
    void mutationCreateSaleUnknownPointOfSale() {
        assertCreateSaleFails(createSale(
                "SALE-X",
                customer -> customer.setValue("name", "Max Mustermann"),
                pointOfSale -> pointOfSale.setValue("id", UUID.randomUUID())));
    }

    @Test
    void mutationCreateSaleBlankCustomerName() {
        assertCreateSaleFails(createSale(
                "SALE-X",
                customer -> customer.setValue("name", ""),
                pointOfSale -> pointOfSale.setValue("externalId", "POS-X")));
    }

    @Test
    void mutationCreateSaleBlankPointOfSaleExternalId() {
        assertCreateSaleFails(createSale(
                "SALE-X",
                customer -> customer.setValue("name", "Max Mustermann"),
                pointOfSale -> pointOfSale.setValue("externalId", "")));
    }
    @Test
    void mutationCreateSaleBlankProductExternalId() {
        assertCreateSaleFails(createSale(
                "SALE-X",
                customer -> customer.setValue("name", "Max Mustermann"),
                pointOfSale -> pointOfSale.setValue("externalId", "POS-X"),
                product -> product
                        .setValue("externalId", "")
                        .setValue("price", new BigDecimal("1.00"))));
    }

    @Test
    void mutationCreateSaleNonPositiveProductAmount() {
        assertCreateSaleFails(createSale(
                "SALE-X",
                customer -> customer.setValue("name", "Max Mustermann"),
                pointOfSale -> pointOfSale.setValue("externalId", "POS-X"),
                product -> product
                        .setValue("externalId", "PROD-1")
                        .setValue("amount", 0)
                        .setValue("price", new BigDecimal("1.00"))));
    }

    @Test
    void mutationCreateSaleMissingProductPrice() {
        assertCreateSaleFails(createSale(
                "SALE-X",
                customer -> customer.setValue("name", "Max Mustermann"),
                pointOfSale -> pointOfSale.setValue("externalId", "POS-X"),
                product -> product.setValue("externalId", "PROD-1")));
    }

    @SafeVarargs
    private static String createSale(
            final String externalId,
            final Consumer<GraphqlBuilder.InputBuilder> customer,
            final Consumer<GraphqlBuilder.InputBuilder> pointOfSale,
            final Consumer<GraphqlBuilder.InputBuilder>... allProduct) {
        final var allProductConsumer = List.of(allProduct);
        return GraphqlBuilder
                .mutation("createSale")
                .setArgument("input", input -> input
                        .setValue("externalId", externalId)
                        .setObject("customer", customer)
                        .setObject("pointOfSale", pointOfSale)
                        .setArray("allProduct", array -> allProductConsumer.forEach(array::add)))
                .addField("sale", sale -> sale
                        .addField("externalId")
                        .addField("priceTotal", price -> price
                                .addField("value")
                                .addField("currency")))
                .addField("customer", customer1 -> customer1
                        .addField("id")
                        .addField("name"))
                .addField("pointOfSale", location -> location
                        .addField("id")
                        .addField("externalId"))
                .writeJson();
    }

    private void assertCreateSaleFails(final String document) {
        graphQlTester.document(document)
                .execute()
                .errors()
                .satisfy(allError -> assertFalse(allError.isEmpty()));
    }
}
