package esy.api.shared;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

import java.util.Currency;

public final class CurrencyUnitValidator implements ConstraintValidator<CurrencyUnit, Price> {

    private Currency expected = Currency.getInstance("EUR");

    @Override
    public void initialize(final CurrencyUnit annotation) {
        this.expected = Currency.getInstance(annotation.value());
    }

    @Override
    public boolean isValid(final @Nullable Price price, final ConstraintValidatorContext context) {
        if (price == null || price.getCurrency() == null) {
            return true;
        }
        return expected.equals(price.getCurrency());
    }
}
