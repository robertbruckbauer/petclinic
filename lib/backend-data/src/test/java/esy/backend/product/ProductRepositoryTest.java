package esy.backend.product;

import esy.backend.sale.SaleRepository;
import esy.api.product.Product;
import esy.api.product.QProduct;
import esy.api.shared.Price;
import esy.rest.JsonJpaBuilder;
import esy.spring.RepositoryTest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class ProductRepositoryTest {

    private static final UUID SALE_ID = UUID.fromString("26100ce6-a001-7783-7705-e8b7dd5a5258");

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SaleRepository saleRepository;

    static Product createWithExternalId(final String externalId) {
        return JsonJpaBuilder.of(Product.class)
                .setValue(QProduct.product.amount, 1)
                .setValue(QProduct.product.price, Price.of("10.00"))
                .setValue(QProduct.product.priceLocal, Price.of("11.00", "USD"))
                .setValue(QProduct.product.externalId, externalId)
                .build();
    }

    @Test
    void findProductNoElement() {
        assertEquals(0, productRepository.count());
        assertTrue(productRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(productRepository.existsById(entityId));
        assertFalse(productRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void findProduct() {
        assertEquals(3, productRepository.count());
        final var allEntity = productRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(productRepository.existsById(entityId));
        assertTrue(productRepository.findById(entityId).isPresent());
        final var productA1 = productRepository.findOne(QProduct.product.externalId.eq("PROD-A1")).orElseThrow();
        assertEquals(SALE_ID, productA1.getSale().getId());
        assertEquals(0, productA1.getRank());
        assertEquals(1, productA1.getAmount());
        assertEquals(Price.of("10.00"), productA1.getPrice());
        assertEquals(Price.of("10.00"), productA1.getPriceLocal());
        final var productA2 = productRepository.findOne(QProduct.product.externalId.eq("PROD-A2")).orElseThrow();
        assertEquals(1, productA2.getRank());
        assertEquals(Price.of("5.00"), productA2.getPrice());
        assertEquals(Price.of("5.50", "USD"), productA2.getPriceLocal());
        final var productB1 = productRepository.findOne(QProduct.product.externalId.eq("PROD-B1")).orElseThrow();
        assertEquals(Price.of("7.50"), productB1.getPrice());
        assertEquals(Price.of("8.00", "CHF"), productB1.getPriceLocal());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void findAllBySaleIdInOrdered() {
        assertTrue(productRepository.findAllBySaleIdInOrdered(List.of()).isEmpty());
        final var allProduct = productRepository.findAllBySaleIdInOrdered(List.of(SALE_ID));
        assertEquals(2, allProduct.size());
        assertEquals("PROD-A1", allProduct.getFirst().getExternalId());
        assertEquals("PROD-A2", allProduct.getLast().getExternalId());
    }

    static Stream<Product> saveProduct() {
        return Stream.of(
                createWithExternalId("PROD-X"),
                JsonJpaBuilder.of(Product.class)
                        .setValue(QProduct.product.rank, 2)
                        .setValue(QProduct.product.amount, 2)
                        .setValue(QProduct.product.price, Price.of("4.50"))
                        .setValue(QProduct.product.priceLocal, Price.of("5.00", "CHF"))
                        .setValue(QProduct.product.externalId, "PROD-Y")
                        .build());
    }

    @ParameterizedTest
    @MethodSource
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void saveProduct(final Product entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());
        assertNull(entity0.getSale());

        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        final var entity1 = productRepository.saveAndFlush(entity0.setSale(sale));
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertTrue(entity1.isEqual(entity0));
        assertEquals(SALE_ID, entity1.getSale().getId());
        assertEquals(entity0.getPrice(), entity1.getPrice());
        assertEquals(entity0.getPriceLocal(), entity1.getPriceLocal());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void saveProductRecalculatesSalePriceTotal() {
        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        assertEquals(Price.of("20.00"), sale.getPriceTotal());
        final var entity = createWithExternalId("PROD-X").setAmount(3).setPrice(Price.of("4.00"));
        productRepository.saveAndFlush(entity.setSale(sale));
        assertEquals(Price.of("32.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void saveProductAmountRecalculatesSalePriceTotal() {
        final var product = productRepository.findOne(QProduct.product.externalId.eq("PROD-A1")).orElseThrow();
        assertEquals(Price.of("20.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
        productRepository.saveAndFlush(product.setAmount(4));
        assertEquals(Price.of("50.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void saveProductPriceRecalculatesSalePriceTotal() {
        final var product = productRepository.findOne(QProduct.product.externalId.eq("PROD-A1")).orElseThrow();
        assertEquals(Price.of("20.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
        productRepository.saveAndFlush(product.setPrice(Price.of("12.50")));
        assertEquals(Price.of("22.50"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void saveProductPriceLocalKeepsSalePriceTotal() {
        final var product = productRepository.findOne(QProduct.product.externalId.eq("PROD-A1")).orElseThrow();
        productRepository.saveAndFlush(product.setPriceLocal(Price.of("99.00", "USD")));
        assertEquals(Price.of("20.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void deleteProductRecalculatesSalePriceTotal() {
        final var product = productRepository.findOne(QProduct.product.externalId.eq("PROD-A1")).orElseThrow();
        assertEquals(Price.of("20.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
        productRepository.delete(product);
        productRepository.flush();
        assertFalse(productRepository.findById(product.getId()).isPresent());
        assertEquals(Price.of("10.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void saveProductNotNullConstraint(final String externalId) {
        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        final var entity = createWithExternalId(externalId).setSale(sale);
        assertThrows(ConstraintViolationException.class, () -> productRepository.saveAndFlush(entity));
    }
}
