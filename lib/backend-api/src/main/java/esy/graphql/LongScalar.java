package esy.graphql;

import graphql.GraphQLContext;
import graphql.execution.CoercedVariables;
import graphql.language.IntValue;
import graphql.language.StringValue;
import graphql.language.Value;
import graphql.schema.*;

import org.jspecify.annotations.Nullable;

import java.math.BigInteger;
import java.util.Locale;

public class LongScalar {
    private LongScalar() {}

    static final String SCALAR_NAME = "Long";

    public static GraphQLScalarType createScalarType() {
        return GraphQLScalarType.newScalar()
                .name(SCALAR_NAME)
                .description("Custom scalar for 64-bit signed integers (Java long). GraphQL Int is limited to 32-bit.")
                .coercing(new Coercing<Long, Long>() {

                    @Override
                    public Long serialize(final Object input, final GraphQLContext context, final Locale locale) throws CoercingSerializeException {
                        return toLong(input, CoercingSerializeException::new);
                    }

                    @Override
                    public Long parseValue(final Object input, final GraphQLContext context, final Locale locale) throws CoercingParseValueException {
                        return toLong(input, CoercingParseValueException::new);
                    }

                    @Override
                    public Long parseLiteral(final Value<?> input, final CoercedVariables variables, final GraphQLContext context, final Locale locale) throws CoercingParseLiteralException {
                        if (input instanceof IntValue intValue) {
                            return toLongExact(intValue.getValue(), CoercingParseLiteralException::new);
                        }
                        if (input instanceof StringValue stringValue) {
                            return toLong(stringValue.getValue(), CoercingParseLiteralException::new);
                        }
                        throw new CoercingParseLiteralException(String.format(
                                "Invalid type %s. Expected IntValue or StringValue.",
                                input.getClass().getName()));
                    }
                }).build();
    }

    @FunctionalInterface
    private interface ExceptionFactory {
        RuntimeException create(String message, @Nullable Throwable cause);
    }

    private static Long toLong(final Object input, final ExceptionFactory exceptionFactory) {
        if (input instanceof Long value) {
            return value;
        }
        if (input instanceof Integer value) {
            return value.longValue();
        }
        if (input instanceof Short value) {
            return value.longValue();
        }
        if (input instanceof Byte value) {
            return value.longValue();
        }
        if (input instanceof BigInteger value) {
            return toLongExact(value, exceptionFactory);
        }
        if (input instanceof String value) {
            try {
                return Long.valueOf(value);
            } catch (final NumberFormatException e) {
                throw exceptionFactory.create(String.format(
                        "Invalid input '%s'. Expected a 64-bit signed integer.",
                        value), e);
            }
        }
        throw exceptionFactory.create(String.format(
                "Invalid type %s. Expected %s.",
                input.getClass().getName(),
                SCALAR_NAME), null);
    }

    private static Long toLongExact(final BigInteger value, final ExceptionFactory exceptionFactory) {
        try {
            return value.longValueExact();
        } catch (final ArithmeticException e) {
            throw exceptionFactory.create(String.format(
                    "Invalid input '%s'. Expected a 64-bit signed integer.",
                    value), e);
        }
    }
}
