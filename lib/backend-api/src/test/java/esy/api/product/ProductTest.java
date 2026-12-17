package esy.api.product;

import esy.api.shared.Price;
import esy.api.sale.SaleTest;
import esy.rest.JsonJpaBuilder;
import esy.rest.JsonJpaMapper;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("fast")
public class ProductTest {

    public static Product createWithExternalId(@Nullable final String externalId) {
        return JsonJpaBuilder.of(Product.class)
                .setValue(QProduct.product.rank, 0)
                .setValue(QProduct.product.amount, 2)
                .setValue(QProduct.product.externalId, externalId)
                .build()
                .setPrice(Price.of("10.00"))
                .setPriceLocal(Price.of("11.00", "USD"))
                .setSale(SaleTest.createWithExternalId("APL445H"));
    }

    @Test
    void equalsHashcodeToString() {
        final var externalId = "PROD-1";
        final var entity = createWithExternalId(externalId);
        // Identisches Objekt
        assertTrue(entity.equals(entity));
        assertTrue(entity.isEqual(entity));
        assertEquals(entity.hashCode(), entity.hashCode());
        assertEquals(entity.toString(), entity.toString());
        // Gleiches Objekt
        final var clone = createWithExternalId(externalId).setSale(entity.getSale());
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
        final var entity = createWithExternalId("PROD-1");
        final var json = new JsonJpaMapper().parseJsonNode(entity.writeJson());
        assertFalse(json.at("/version").isMissingNode());
        assertFalse(json.at("/id").isMissingNode());
        assertFalse(json.at("/rank").isMissingNode());
        assertFalse(json.at("/amount").isMissingNode());
        assertFalse(json.at("/price/value").isMissingNode());
        assertFalse(json.at("/price/currency").isMissingNode());
        assertFalse(json.at("/priceLocal/value").isMissingNode());
        assertFalse(json.at("/priceLocal/currency").isMissingNode());
        assertFalse(json.at("/externalId").isMissingNode());
        assertTrue(json.at("/sale").isMissingNode());
    }

    @Test
    void withId() {
        final var entity0 = createWithExternalId("PROD-1");
        assertNotNull(entity0.getId());
        assertNotNull(entity0.getExternalId());
        final var entity1 = entity0.withId(entity0.getId());
        assertSame(entity0, entity1);
        assertTrue(entity0.isEqual(entity1));
        final var entity2 = entity0.withId(UUID.randomUUID());
        assertNotSame(entity0, entity2);
        assertTrue(entity0.isEqual(entity2));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 3})
    void jsonRank(final int rank) {
        final var entity = createWithExternalId("PROD-1").setRank(rank);
        assertDoesNotThrow(entity::verify);
        assertEquals(rank, entity.getRank());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5})
    void jsonAmount(final int amount) {
        final var entity = createWithExternalId("PROD-1").setAmount(amount);
        assertDoesNotThrow(entity::verify);
        assertEquals(amount, entity.getAmount());
    }

    static Stream<Product> jsonAmountConstraints() {
        return Stream.of(
                createWithExternalId("PROD-1").setAmount(0),
                createWithExternalId("PROD-1").setAmount(-1));
    }

    @ParameterizedTest
    @MethodSource
    void jsonAmountConstraints(final Product entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "12.50"})
    void jsonPrice(final String value) {
        final var price = Price.of(value);
        final var entity = createWithExternalId("PROD-1").setPrice(price);
        assertDoesNotThrow(entity::verify);
        assertEquals(price, entity.getPrice());
    }

    static Stream<Product> jsonPriceConstraints() {
        return Stream.of(
                createWithExternalId("PROD-1").setPrice(Price.of("-0.01")),
                createWithExternalId("PROD-1").setPrice(Price.of("1.00", "USD")));
    }

    @ParameterizedTest
    @MethodSource
    void jsonPriceConstraints(final Product entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @ParameterizedTest
    @ValueSource(strings = {"EUR", "USD", "CHF"})
    void jsonPriceLocal(final String currency) {
        final var priceLocal = Price.of("0.01", currency);
        final var entity = createWithExternalId("PROD-1").setPriceLocal(priceLocal);
        assertDoesNotThrow(entity::verify);
        assertEquals(priceLocal, entity.getPriceLocal());
    }

    static Stream<Product> jsonPriceLocalConstraints() {
        return Stream.of(
                createWithExternalId("PROD-1").setPriceLocal(Price.of("0.00", "USD")),
                createWithExternalId("PROD-1").setPriceLocal(Price.of("-1.00", "USD")));
    }

    @ParameterizedTest
    @MethodSource
    void jsonPriceLocalConstraints(final Product entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @Test
    void jsonExternalId() {
        final var externalId = "PROD-1";
        final var entity = createWithExternalId(externalId);
        assertDoesNotThrow(entity::verify);
        assertEquals(externalId, entity.getExternalId());
    }

    static Stream<Product> jsonExternalIdConstraints() {
        return Stream.of(
                createWithExternalId(null),
                createWithExternalId(""),
                createWithExternalId(" "),
                createWithExternalId("\t"),
                createWithExternalId("\n"));
    }

    @ParameterizedTest
    @MethodSource
    void jsonExternalIdConstraints(final Product entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @Test
    void jsonSale() {
        final var sale = SaleTest.createWithExternalId("C3PO");
        final var entity = createWithExternalId("PROD-1").setSale(sale);
        assertDoesNotThrow(entity::verify);
        assertSame(sale, entity.getSale());
    }
}
