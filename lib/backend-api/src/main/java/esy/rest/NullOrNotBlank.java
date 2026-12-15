package esy.rest;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import org.hibernate.validator.constraints.CompositionType;
import org.hibernate.validator.constraints.ConstraintComposition;

import java.lang.annotation.*;

/**
 * Accepts {@code null} or a non-blank character sequence.
 * <p>
 * Jakarta's {@link NotBlank} means "not null and not empty/whitespace", so it cannot
 * express an optional string that must be non-blank only when present. Most other
 * constraints treat {@code null} as valid; {@link NotBlank} and {@link jakarta.validation.constraints.NotEmpty}
 * are the exceptions.
 * <p>
 * There is no single standard annotation for "null is OK; if present, must not be blank".
 * Putting {@link Null} and {@link NotBlank} directly on a field does not work either:
 * Bean Validation combines field constraints with AND semantics, so both would have to
 * pass, which is impossible for any value.
 * <p>
 * This annotation packages an OR composition of {@link Null} and {@link NotBlank}
 * (via {@link ConstraintComposition}) so optional string properties can reject
 * {@code ""} and whitespace while still accepting {@code null}.
 */
@ConstraintComposition(CompositionType.OR)
@Null
@NotBlank
@ReportAsSingleViolation
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@Documented
public @interface NullOrNotBlank {

    String message() default "must be null or not blank";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
