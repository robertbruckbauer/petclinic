package esy.graphql;

import graphql.GraphQLContext;
import graphql.execution.CoercedVariables;
import graphql.language.StringValue;
import graphql.language.Value;
import graphql.schema.*;

import java.util.Currency;
import java.util.Locale;

public class CurrencyScalar {
    private CurrencyScalar() {}

    static final String SCALAR_NAME = "Currency";

    public static GraphQLScalarType createScalarType() {
        return GraphQLScalarType.newScalar()
                .name(SCALAR_NAME)
                .description("Custom scalar for ISO 4217 currency codes (Java Currency), e.g. 'EUR'.")
                .coercing(new Coercing<Currency, String>() {

                    @Override
                    public String serialize(final Object input, final GraphQLContext context, final Locale locale) throws CoercingSerializeException {
                        if (input instanceof Currency currency) {
                            return currency.getCurrencyCode();
                        }
                        throw new CoercingSerializeException(String.format(
                                "Invalid type %s. Expected %s.",
                                input.getClass().getName(),
                                SCALAR_NAME));
                    }

                    @Override
                    public Currency parseValue(final Object input, final GraphQLContext context, final Locale locale) throws CoercingParseValueException {
                        if (input instanceof String code) {
                            try {
                                return Currency.getInstance(code);
                            } catch (final IllegalArgumentException e) {
                                throw new CoercingParseValueException(String.format(
                                        "Invalid input '%s'. Expected an ISO 4217 currency code.",
                                        code), e);
                            }
                        }
                        throw new CoercingParseValueException(String.format(
                                "Invalid type %s. Expected String.",
                                input.getClass().getName()));
                    }

                    @Override
                    public Currency parseLiteral(final Value<?> input, final CoercedVariables variables, final GraphQLContext context, final Locale locale) throws CoercingParseLiteralException {
                        if (input instanceof StringValue code) {
                            try {
                                return Currency.getInstance(code.getValue());
                            } catch (final IllegalArgumentException e) {
                                throw new CoercingParseLiteralException(String.format(
                                        "Invalid input '%s'. Expected an ISO 4217 currency code.",
                                        code.getValue()), e);
                            }
                        }
                        throw new CoercingParseLiteralException(String.format(
                                "Invalid type %s. Expected StringValue.",
                                input.getClass().getName()));
                    }
                }).build();
    }
}
