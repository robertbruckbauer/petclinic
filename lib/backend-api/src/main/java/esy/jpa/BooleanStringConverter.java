package esy.jpa;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.jspecify.annotations.Nullable;

@Converter
public final class BooleanStringConverter implements AttributeConverter<Boolean, String> {

    @Override
    public String convertToDatabaseColumn(@Nullable final Boolean value) {
        return Boolean.TRUE.equals(value) ? "T" : "F";
    }

    @Override
    public Boolean convertToEntityAttribute(@Nullable final String value) {
        if ("T".equals(value)) {
            return Boolean.TRUE;
        }
        if ("F".equals(value)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Expected T or F, got: " + value);
    }
}
