package esy.backend;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PessimisticLockException;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;

import java.io.FileNotFoundException;
import java.io.UncheckedIOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.NoSuchFileException;
import java.util.MissingResourceException;
import java.util.NoSuchElementException;

@Component
public class EndpointExceptionResolver {

    // tag::resolveStatus[]
    @SuppressWarnings("java:S3776") // allow complexity
    public HttpStatus resolveStatus(final Exception cause) {
        if (cause instanceof AuthenticationException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (cause instanceof AccessDeniedException) {
            return HttpStatus.FORBIDDEN;
        }
        if (cause instanceof DataRetrievalFailureException) {
            return HttpStatus.NOT_FOUND;
        }
        if (cause instanceof EntityNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (cause instanceof ResourceAccessException) {
            return HttpStatus.NOT_FOUND;
        }
        if (cause instanceof MissingResourceException) {
            return HttpStatus.NOT_FOUND;
        }
        if (cause instanceof NoSuchElementException) {
            return HttpStatus.NOT_FOUND;
        }
        if (cause instanceof NoSuchFileException) {
            return HttpStatus.NOT_FOUND;
        }
        if (cause instanceof FileNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (cause instanceof UncheckedIOException) {
            return resolveStatus(((UncheckedIOException) cause).getCause());
        }
        if (cause instanceof DataIntegrityViolationException) {
            return HttpStatus.CONFLICT;
        }
        if (cause instanceof ConcurrencyFailureException) {
            return HttpStatus.CONFLICT;
        }
        if (cause instanceof EntityExistsException) {
            return HttpStatus.CONFLICT;
        }
        if (cause instanceof OptimisticLockException) {
            return HttpStatus.CONFLICT;
        }
        if (cause instanceof PessimisticLockException) {
            return HttpStatus.CONFLICT;
        }
        if (cause instanceof InvalidDataAccessApiUsageException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (cause instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (cause instanceof IllegalStateException) {
            return HttpStatus.BAD_REQUEST;
        }
        if (cause instanceof BadSqlGrammarException) {
            return HttpStatus.NOT_IMPLEMENTED;
        }
        if (cause instanceof UnsupportedEncodingException) {
            return HttpStatus.NOT_IMPLEMENTED;
        }
        if (cause instanceof UnsupportedOperationException) {
            return HttpStatus.NOT_IMPLEMENTED;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
    // end::resolveStatus[]

    public HttpStatus resolveStatus(final HttpServletResponse response) {
        final var statusCode = response.getStatus();
        try {
            return HttpStatus.valueOf(statusCode);
        }
        catch (Exception e) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    public @Nullable String resolveCause(final @Nullable WebRequest request) {
        if (request == null) {
            return null;
        }
        final var cause = request.getAttribute(RequestDispatcher.ERROR_MESSAGE, RequestAttributes.SCOPE_REQUEST);
        if (cause == null) {
            return null;
        }
        final var message = cause.toString();
        if (message != null && !message.isBlank()) {
            return message;
        }
        return cause.getClass().getSimpleName();
    }

    public @Nullable String resolveCause(final @Nullable Exception cause) {
        if (cause == null) {
            return null;
        }
        final var message = NestedExceptionUtils.getMostSpecificCause(cause).getMessage();
        if (message != null && !message.isBlank()) {
            return message;
        }
        return cause.getClass().getSimpleName();
    }
}
