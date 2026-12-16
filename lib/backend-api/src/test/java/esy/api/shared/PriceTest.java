package esy.api.shared;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.*;

@Tag("fast")
class PriceTest {

    @Test
    void of() {
        final var price = Price.of("12.50");
        assertEquals(new BigDecimal("12.50"), price.getValue());
        assertEquals(Currency.getInstance("EUR"), price.getCurrency());
        assertEquals(Price.of("11.00", "USD"), Price.of(new BigDecimal("11.00"), Currency.getInstance("USD")));
    }

    @Test
    void ofRoundsHalfUpToTwoDigits() {
        assertEquals(new BigDecimal("12.35"), Price.of("12.345").getValue());
        assertEquals(new BigDecimal("12.35"), Price.of("12.346").getValue());
        assertEquals(new BigDecimal("12.34"), Price.of(new BigDecimal("12.344"), Currency.getInstance("EUR")).getValue());
    }

    @Test
    void ofDefault() {
        final var price = new Price();
        assertEquals(new BigDecimal("0.00"), price.getValue());
        assertEquals(Currency.getInstance("EUR"), price.getCurrency());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "abc",
            "1,00",
            "12.50EUR"
    })
    void ofValueConstraints(final String value) {
        assertThrows(NumberFormatException.class, () -> Price.of(value));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "NOPE",
            "EU"
    })
    void ofCurrencyConstraints(final String currency) {
        assertThrows(IllegalArgumentException.class, () -> Price.of("1.00", currency));
    }

    @Test
    void equalsHashcode() {
        final var left = Price.of("1.00");
        final var right = Price.of("1.00", "EUR");
        final var other = Price.of("2.00", "USD");
        assertEquals(left, right);
        assertEquals(left.hashCode(), right.hashCode());
        assertNotEquals(left, other);
    }
}
