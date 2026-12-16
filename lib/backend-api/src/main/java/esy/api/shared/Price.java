package esy.api.shared;

import com.fasterxml.jackson.annotation.JsonProperty;
import esy.jpa.CurrencyStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

@Embeddable
@EqualsAndHashCode
@ToString
public final class Price {

    @NotNull
    @Column(name = "value")
    @Getter
    @JsonProperty
    private BigDecimal value;

    @NotNull
    @Convert(converter = CurrencyStringConverter.class)
    @Column(name = "currency")
    @Getter
    @JsonProperty
    private Currency currency;

    Price() {
        this.value = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.currency = Currency.getInstance("EUR");
    }

    public static Price of(final String value) {
        return of(value, "EUR");
    }

    public static Price of(final String value, final String currency) {
        return of(new BigDecimal(value), Currency.getInstance(currency));
    }

    public static Price of(final BigDecimal value, final Currency currency) {
        final var price = new Price();
        price.value = value.setScale(2, RoundingMode.HALF_UP);
        price.currency = currency;
        return price;
    }
}
