package esy.jpa;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.jspecify.annotations.Nullable;

import java.util.Currency;

@Converter
public final class CurrencyStringConverter implements AttributeConverter<Currency, String> {

    @Override
    public String convertToDatabaseColumn(@Nullable final Currency value) {
        if (value == null) {
            throw new IllegalArgumentException("Currency must not be null");
        }
        return value.getCurrencyCode();
    }

    @Override
    public Currency convertToEntityAttribute(@Nullable final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Expected ISO 4217 currency code, got: " + value);
        }
        try {
            return Currency.getInstance(value);
        } catch (final IllegalArgumentException ex) {
            throw new IllegalArgumentException("Expected ISO 4217 currency code, got: " + value, ex);
        }
    }
}
