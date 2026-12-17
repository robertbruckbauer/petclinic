package esy.api.sale;

import esy.api.contact.Contact;
import esy.api.location.Location;
import esy.api.contact.QContact;
import esy.api.location.QLocation;
import esy.api.shared.Option;
import esy.api.shared.OptionTest;
import esy.api.shared.QOption;
import esy.api.shared.Price;
import esy.api.product.ProductTest;
import esy.rest.JsonJpaBuilder;
import esy.rest.JsonJpaMapper;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("fast")
public class SaleTest {

    static Contact createCustomer() {
        return JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, "Max Mustermann")
                .build();
    }

    static Location createLocation() {
        return JsonJpaBuilder.of(Location.class)
                .setValue(QLocation.location.externalId, "POS-A")
                .build();
    }

    public static Sale createWithExternalId(@Nullable final String externalId) {
        return JsonJpaBuilder.of(Sale.class)
                .setValue(QSale.sale.externalId, externalId)
                .setArray(QSale.sale.allLabel, "vip", "retail")
                .build()
                .setCustomer(createCustomer())
                .setPointOfSale(createLocation());
    }

    @Test
    void equalsHashcodeToString() {
        final var externalId = "APL445H";
        final var entity = createWithExternalId(externalId);
        // Identisches Objekt
        assertTrue(entity.equals(entity));
        assertTrue(entity.isEqual(entity));
        assertEquals(entity.hashCode(), entity.hashCode());
        assertEquals(entity.toString(), entity.toString());
        // Gleiches Objekt
        final var clone = createWithExternalId(externalId)
                .setCustomer(entity.getCustomer())
                .setPointOfSale(entity.getPointOfSale());
        assertNotSame(entity, clone);
        assertFalse(entity.equals(clone));
        assertTrue(entity.isEqual(clone));
        assertNotEquals(clone.hashCode(), entity.hashCode());
        assertNotEquals(clone.toString(), entity.toString());
        // Anderes Objekt
        final var other = createWithExternalId(externalId.toLowerCase());
        assertNotSame(entity, other);
        assertFalse(entity.equals(other));
        assertFalse(entity.isEqual(other));
        assertNotEquals(other.hashCode(), entity.hashCode());
        assertNotEquals(other.toString(), entity.toString());
        // Kein Objekt
        assertFalse(entity.equals(null));
        assertFalse(entity.isEqual(null));
        // Falsches Objekt
        assertFalse(entity.equals(this));
    }

    @Test
    void writeJson() {
        final var entity = createWithExternalId("APL445H").addOption(OptionTest.createOption("color", "red"));
        final var json = new JsonJpaMapper().parseJsonNode(entity.writeJson());
        assertFalse(json.at("/version").isMissingNode());
        assertFalse(json.at("/id").isMissingNode());
        assertFalse(json.at("/externalId").isMissingNode());
        assertFalse(json.at("/cancelled").isMissingNode());
        assertFalse(json.at("/priceTotal").isMissingNode());
        assertFalse(json.at("/priceTotal/value").isMissingNode());
        assertFalse(json.at("/priceTotal/currency").isMissingNode());
        assertFalse(json.at("/allLabel").isMissingNode());
        assertFalse(json.at("/allOption").isMissingNode());
        assertTrue(json.at("/customer").isMissingNode());
        assertTrue(json.at("/pointOfSale").isMissingNode());
        assertTrue(json.at("/allProduct").isMissingNode());
        assertTrue(json.at("/invoice").isMissingNode());
    }

    @Test
    void withId() {
        final var entity0 = createWithExternalId("APL445H")
                .addOption(OptionTest.createOption("color", "red"))
                .setAllProduct(List.of(ProductTest.createWithExternalId("PROD-1")));
        assertNotNull(entity0.getId());
        assertNotNull(entity0.getExternalId());
        final var entity1 = entity0.withId(entity0.getId());
        assertSame(entity0, entity1);
        assertTrue(entity0.isEqual(entity1));
        final var entity2 = entity0.withId(UUID.randomUUID());
        assertNotSame(entity0, entity2);
        assertTrue(entity0.isEqual(entity2));
    }

    @Test
    void jsonExternalId() {
        final var externalId = "C3PO";
        final var entity = createWithExternalId(externalId);
        assertDoesNotThrow(entity::verify);
        assertEquals(externalId, entity.getExternalId());
    }

    static Stream<Sale> jsonExternalIdConstraints() {
        return Stream.of(
                createWithExternalId(null),
                createWithExternalId(""),
                createWithExternalId(" "),
                createWithExternalId("\t"),
                createWithExternalId("\n"));
    }

    @ParameterizedTest
    @MethodSource
    void jsonExternalIdConstraints(final Sale entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void jsonCancelled(final boolean cancelled) {
        final var entity = JsonJpaBuilder.of(Sale.class)
                .setValue(QSale.sale.externalId, "C3PO")
                .setValue(QSale.sale.cancelled, cancelled)
                .build();
        assertDoesNotThrow(entity::verify);
        assertEquals(cancelled, entity.isCancelled());
    }

    @Test
    void jsonCancelledDefault() {
        final var entity = createWithExternalId("C3PO");
        assertDoesNotThrow(entity::verify);
        assertFalse(entity.isCancelled());
    }

    @Test
    void jsonPriceTotal() {
        final var entity = createWithExternalId("C3PO");
        assertDoesNotThrow(entity::verify);
        assertEquals(Price.of("0.00"), entity.getPriceTotal());
        assertEquals(new BigDecimal("0.00"), entity.getPriceTotal().getValue());
        assertEquals(Currency.getInstance("EUR"), entity.getPriceTotal().getCurrency());
        entity.mergePriceTotal(new BigDecimal("12.345"));
        assertDoesNotThrow(entity::verify);
        assertEquals(new BigDecimal("12.35"), entity.getPriceTotal().getValue());
        assertEquals(Currency.getInstance("EUR"), entity.getPriceTotal().getCurrency());
    }

    @Test
    void jsonPriceTotalReadOnly() {
        final var entity = Sale.fromJson("""
                {"externalId":"C3PO","priceTotal":{"value":9.99,"currency":"USD"}}
                """);
        assertDoesNotThrow(entity::verify);
        assertEquals(Price.of("0.00"), entity.getPriceTotal());
    }

    @Test
    void jsonCustomer() {
        final var customer = createCustomer();
        final var entity = createWithExternalId("C3PO").setCustomer(customer);
        assertDoesNotThrow(entity::verify);
        assertSame(customer, entity.getCustomer());
    }

    @Test
    void jsonPointOfSale() {
        final var pointOfSale = createLocation();
        final var entity = createWithExternalId("C3PO").setPointOfSale(pointOfSale);
        assertDoesNotThrow(entity::verify);
        assertSame(pointOfSale, entity.getPointOfSale());
    }

    @Test
    void jsonAllLabel() {
        final var entity = createWithExternalId("C3PO").addLabel("vip");
        assertDoesNotThrow(entity::verify);
        assertEquals(2, entity.getAllLabel().size());
        assertEquals("retail", entity.getAllLabel().first());
        assertEquals("vip", entity.getAllLabel().last());
        entity.removeLabel("vip");
        assertEquals(1, entity.getAllLabel().size());
    }

    @Test
    void jsonAllLabelEmpty() {
        final var entity = JsonJpaBuilder.of(Sale.class)
                .setValue(QSale.sale.externalId, "C3PO")
                .build();
        assertDoesNotThrow(entity::verify);
        assertTrue(entity.getAllLabel().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\n"})
    void jsonAllLabelConstraints(final String label) {
        final var entity = createWithExternalId("C3PO").addLabel(label);
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @Test
    void jsonAllOption() {
        final var entity = createWithExternalId("C3PO")
                .addOption(OptionTest.createOption("size", "L"))
                .addOption(OptionTest.createOption("color", "red"))
                .addOption(OptionTest.createOption("color", "red"));
        assertDoesNotThrow(entity::verify);
        assertEquals(2, entity.getAllOption().size());
        assertEquals("color", entity.getAllOption().first().getKey());
        assertEquals("size", entity.getAllOption().last().getKey());
        entity.removeOption(OptionTest.createOption("size", "L"));
        assertEquals(1, entity.getAllOption().size());
    }

    @Test
    void jsonAllOptionEmpty() {
        final var entity = createWithExternalId("C3PO");
        assertDoesNotThrow(entity::verify);
        assertTrue(entity.getAllOption().isEmpty());
    }

    static Stream<Sale> jsonAllOptionConstraints() {
        return Stream.of(
                createWithExternalId("C3PO").addOption(JsonJpaBuilder.of(Option.class)
                        .setValue(QOption.option.key, "")
                        .setValue(QOption.option.value, "red")
                        .build()),
                createWithExternalId("C3PO").addOption(JsonJpaBuilder.of(Option.class)
                        .setValue(QOption.option.key, "color")
                        .setValue(QOption.option.value, " ")
                        .build()));
    }

    @ParameterizedTest
    @MethodSource
    void jsonAllOptionConstraints(final Sale entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @Test
    void jsonAllProduct() {
        final var entity = createWithExternalId("C3PO");
        final var product = ProductTest.createWithExternalId("PROD-1");
        assertDoesNotThrow(entity::verify);
        final var other = createWithExternalId("C3PO")
                .setCustomer(entity.getCustomer())
                .setPointOfSale(entity.getPointOfSale())
                .setAllProduct(List.of(product));
        assertFalse(entity.isEqual(other));
        entity.setAllProduct(List.of(product));
        assertTrue(entity.isEqual(other));
    }

    @Test
    void jsonInvoice() {
        final var entity = createWithExternalId("C3PO");
        assertDoesNotThrow(entity::verify);
        assertNull(entity.getInvoice());
    }
}
