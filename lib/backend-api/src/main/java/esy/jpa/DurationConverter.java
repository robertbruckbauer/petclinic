package esy.jpa;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.jspecify.annotations.Nullable;

import java.time.Duration;

@Converter(autoApply = true)
public class DurationConverter implements AttributeConverter<Duration, Long> {

    @Override // <1>
    public @Nullable Long convertToDatabaseColumn(final @Nullable Duration value) {
        return value == null ? null : value.getSeconds();
    }

    @Override // <2>
    public @Nullable Duration convertToEntityAttribute(final @Nullable Long value) {
        return value == null ? null : Duration.ofSeconds(value);
    }
}
