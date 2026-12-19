package esy.api.shared;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Documented
@Constraint(validatedBy = PriceMinValidator.class)
@Target({METHOD, FIELD, PARAMETER, TYPE_USE})
@Retention(RUNTIME)
public @interface PriceMin {

    String value();

    boolean inclusive() default true;

    String message() default "price value must be at least {value}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
