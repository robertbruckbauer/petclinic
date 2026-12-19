package esy.api.shared;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;

public final class PriceMinValidator implements ConstraintValidator<PriceMin, Price> {

    private BigDecimal min = BigDecimal.ZERO;
    private boolean inclusive = true;

    @Override
    public void initialize(final PriceMin annotation) {
        this.min = new BigDecimal(annotation.value());
        this.inclusive = annotation.inclusive();
    }

    @Override
    public boolean isValid(final @Nullable Price price, final ConstraintValidatorContext context) {
        if (price == null || price.getValue() == null) {
            return true;
        }
        final var comparison = price.getValue().compareTo(min);
        return inclusive ? comparison >= 0 : comparison > 0;
    }
}
