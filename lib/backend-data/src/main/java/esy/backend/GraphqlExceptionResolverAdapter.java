package esy.backend;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class GraphqlExceptionResolverAdapter extends DataFetcherExceptionResolverAdapter {

    private final EndpointExceptionResolver exceptionResolver;

    @Override
    protected @Nullable GraphQLError resolveToSingleError(final Throwable cause, final DataFetchingEnvironment env) {
        if (!(cause instanceof Exception exception)) {
            return null;
        }
        final var status = exceptionResolver.resolveStatus(exception);
        return GraphqlErrorBuilder.newError(env)
                .errorType(toErrorType(status))
                .message(exceptionResolver.resolveCause(exception))
                .extensions(Map.of("status", status.value()))
                .build();
    }

    private static ErrorType toErrorType(final HttpStatus status) {
        if (status == HttpStatus.NOT_FOUND) {
            return ErrorType.NOT_FOUND;
        }
        if (status == HttpStatus.UNAUTHORIZED) {
            return ErrorType.UNAUTHORIZED;
        }
        if (status == HttpStatus.FORBIDDEN) {
            return ErrorType.FORBIDDEN;
        }
        if (status.is4xxClientError()) {
            return ErrorType.BAD_REQUEST;
        }
        return ErrorType.INTERNAL_ERROR;
    }
}
