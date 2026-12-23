package esy.backend.sale;

import esy.backend.contact.ContactRepository;
import esy.backend.location.LocationRepository;
import esy.backend.product.ProductRepository;
import esy.api.sale.QSale;
import esy.api.sale.Sale;
import esy.api.shared.Option;
import esy.api.shared.Price;
import esy.api.shared.QOption;
import esy.rest.JsonJpaBuilder;
import esy.spring.RepositoryTest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class SaleRepositoryTest {

    private static final UUID SALE_ID = UUID.fromString("26100ce6-a001-7783-7705-e8b7dd5a5258");
    private static final UUID INVOICE_ID = UUID.fromString("a644f721-a001-e347-16db-0ad486f7d597");
    static final UUID SALE_EMPTY_ID = UUID.fromString("26100ce6-c001-7783-7705-e8b7dd5a5258");
    static final UUID CUSTOMER_ID = UUID.fromString("22b57b9d-a001-1e47-555c-486f8862d91f");
    static final UUID LOCATION_ID = UUID.fromString("a2c32479-a001-06e4-161d-9a0e2228173b");

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private ProductRepository productRepository;

    static Sale createWithExternalId(final String externalId) {
        return JsonJpaBuilder.of(Sale.class)
                .setValue(QSale.sale.externalId, externalId)
                .build();
    }

    static Option createOption(final String key, final String value) {
        return JsonJpaBuilder.of(Option.class)
                .setValue(QOption.option.key, key)
                .setValue(QOption.option.value, value)
                .build();
    }

    @Test
    void findSaleNoElement() {
        assertEquals(0, saleRepository.count());
        assertTrue(saleRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(saleRepository.existsById(entityId));
        assertFalse(saleRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void findSale() {
        assertEquals(3, saleRepository.count());
        final var allEntity = saleRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(saleRepository.existsById(entityId));
        assertTrue(saleRepository.findById(entityId).isPresent());
        final var saleA1 = saleRepository.findOne(QSale.sale.externalId.eq("A1")).orElseThrow();
        assertFalse(saleA1.isCancelled());
        assertEquals(Price.of("20.00"), saleA1.getPriceTotal());
        assertNotNull(saleA1.getCustomer());
        assertNotNull(saleA1.getPointOfSale());
        assertEquals(2, saleA1.getAllLabel().size());
        assertEquals("retail", saleA1.getAllLabel().first());
        assertEquals("vip", saleA1.getAllLabel().last());
        assertEquals(2, saleA1.getAllOption().size());
        assertEquals("color", saleA1.getAllOption().first().getKey());
        assertEquals("size", saleA1.getAllOption().last().getKey());
        final var saleB2 = saleRepository.findOne(QSale.sale.externalId.eq("B2")).orElseThrow();
        assertEquals(Price.of("22.50"), saleB2.getPriceTotal());
        assertEquals(1, saleB2.getAllLabel().size());
        assertEquals(1, saleB2.getAllOption().size());
        final var saleC3 = saleRepository.findOne(QSale.sale.externalId.eq("C3")).orElseThrow();
        assertEquals(Price.of("0.00"), saleC3.getPriceTotal());
        assertTrue(saleC3.getAllLabel().isEmpty());
        assertTrue(saleC3.getAllOption().isEmpty());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void findSaleInvoice() {
        final var saleA1 = saleRepository.findById(SALE_ID).orElseThrow();
        assertNotNull(saleA1.getInvoice());
        assertEquals(INVOICE_ID, saleA1.getInvoice().getId());
        final var saleC3 = saleRepository.findById(SALE_EMPTY_ID).orElseThrow();
        assertNull(saleC3.getInvoice());
    }
    static Stream<Sale> saveSale() {
        return Stream.of(
                JsonJpaBuilder.of(Sale.class)
                        .setValue(QSale.sale.externalId, "R2D2")
                        .setArray(QSale.sale.allLabel, "vip", "retail")
                        .setArray(QSale.sale.allOption, createOption("color", "red"), createOption("size", "L"))
                        .build(),
                JsonJpaBuilder.of(Sale.class)
                        .setValue(QSale.sale.externalId, "0815")
                        .setArray(QSale.sale.allLabel, "wholesale")
                        .build());
    }

    @ParameterizedTest
    @MethodSource
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void saveSale(final Sale entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());
        assertNull(entity0.getCustomer());
        assertNull(entity0.getPointOfSale());

        final var customer = contactRepository.findById(CUSTOMER_ID).orElseThrow();
        final var pointOfSale = locationRepository.findById(LOCATION_ID).orElseThrow();
        final var entity1 = saleRepository.saveAndFlush(entity0.setCustomer(customer).setPointOfSale(pointOfSale));
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertTrue(entity1.isEqual(entity0));
        assertFalse(entity1.isCancelled());
        assertEquals(Price.of("0.00"), entity1.getPriceTotal());
        assertEquals(CUSTOMER_ID, entity1.getCustomer().getId());
        assertEquals(LOCATION_ID, entity1.getPointOfSale().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void saveSaleAllProductRecalculatesPriceTotal() {
        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        assertEquals(Price.of("20.00"), sale.getPriceTotal());
        assertEquals(2, productRepository.findAllBySaleIdInOrdered(List.of(SALE_ID)).size());
        saleRepository.saveAndFlush(sale.setAllProduct(List.of()));
        assertEquals(Price.of("0.00"), saleRepository.findById(SALE_ID).orElseThrow().getPriceTotal());
        assertTrue(productRepository.findAllBySaleIdInOrdered(List.of(SALE_ID)).isEmpty());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void saveSaleEmptyPriceTotalStaysZero() {
        final var sale = saleRepository.findById(SALE_EMPTY_ID).orElseThrow();
        assertTrue(productRepository.findAllBySaleIdInOrdered(List.of(SALE_EMPTY_ID)).isEmpty());
        saleRepository.saveAndFlush(sale.setAllProduct(List.of()));
        assertEquals(Price.of("0.00"), saleRepository.findById(SALE_EMPTY_ID).orElseThrow().getPriceTotal());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void saveSaleUniqueConstraint() {
        final var customer = contactRepository.findById(CUSTOMER_ID).orElseThrow();
        final var pointOfSale = locationRepository.findById(LOCATION_ID).orElseThrow();
        final var entity = createWithExternalId("A1").setCustomer(customer).setPointOfSale(pointOfSale);
        assertThrows(DataIntegrityViolationException.class, () -> saleRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void saveSaleNotNullConstraint(final String externalId) {
        final var customer = contactRepository.findById(CUSTOMER_ID).orElseThrow();
        final var pointOfSale = locationRepository.findById(LOCATION_ID).orElseThrow();
        final var entity = createWithExternalId(externalId).setCustomer(customer).setPointOfSale(pointOfSale);
        assertThrows(ConstraintViolationException.class, () -> saleRepository.saveAndFlush(entity));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void saveSaleCustomerNotNullConstraint() {
        final var pointOfSale = locationRepository.findById(LOCATION_ID).orElseThrow();
        final var entity = createWithExternalId("R2D2").setPointOfSale(pointOfSale);
        assertThrows(RuntimeException.class, () -> saleRepository.saveAndFlush(entity));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql"})
    void saveSalePointOfSaleNotNullConstraint() {
        final var customer = contactRepository.findById(CUSTOMER_ID).orElseThrow();
        final var entity = createWithExternalId("R2D2").setCustomer(customer);
        assertThrows(RuntimeException.class, () -> saleRepository.saveAndFlush(entity));
    }
}
