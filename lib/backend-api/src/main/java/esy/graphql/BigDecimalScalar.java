package esy.graphql;

import graphql.GraphQLContext;
import graphql.execution.CoercedVariables;
import graphql.language.FloatValue;
import graphql.language.IntValue;
import graphql.language.StringValue;
import graphql.language.Value;
import graphql.schema.*;

import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Locale;

public class BigDecimalScalar {
    private BigDecimalScalar() {}

    static final String SCALAR_NAME = "BigDecimal";

    public static GraphQLScalarType createScalarType() {
        return GraphQLScalarType.newScalar()
                .name(SCALAR_NAME)
                .description("Custom scalar for arbitrary-precision decimal numbers (Java BigDecimal).")
                .coercing(new Coercing<BigDecimal, BigDecimal>() {

                    @Override
                    public BigDecimal serialize(final Object input, final GraphQLContext context, final Locale locale) throws CoercingSerializeException {
                        return toBigDecimal(input, CoercingSerializeException::new);
                    }

                    @Override
                    public BigDecimal parseValue(final Object input, final GraphQLContext context, final Locale locale) throws CoercingParseValueException {
                        return toBigDecimal(input, CoercingParseValueException::new);
                    }

                    @Override
                    public BigDecimal parseLiteral(final Value<?> input, final CoercedVariables variables, final GraphQLContext context, final Locale locale) throws CoercingParseLiteralException {
                        if (input instanceof IntValue intValue) {
                            return new BigDecimal(intValue.getValue());
                        }
                        if (input instanceof FloatValue floatValue) {
                            return floatValue.getValue();
                        }
                        if (input instanceof StringValue stringValue) {
                            return toBigDecimal(stringValue.getValue(), CoercingParseLiteralException::new);
                        }
                        throw new CoercingParseLiteralException(String.format(
                                "Invalid type %s. Expected IntValue, FloatValue or StringValue.",
                                input.getClass().getName()));
                    }
                }).build();
    }

    @FunctionalInterface
    private interface ExceptionFactory {
        RuntimeException create(String message, @Nullable Throwable cause);
    }

    private static BigDecimal toBigDecimal(final Object input, final ExceptionFactory exceptionFactory) {
        if (input instanceof BigDecimal value) {
            return value;
        }
        if (input instanceof Number || input instanceof String) {
            try {
                return new BigDecimal(input.toString());
            } catch (final NumberFormatException e) {
                throw exceptionFactory.create(String.format(
                        "Invalid input '%s'. Expected a decimal number.",
                        input), e);
            }
        }
        throw exceptionFactory.create(String.format(
                "Invalid type %s. Expected %s.",
                input.getClass().getName(),
                SCALAR_NAME), null);
    }
}
