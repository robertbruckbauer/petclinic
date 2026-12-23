package esy.backend;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.data.rest.webmvc.support.ETagDoesntMatchException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
@RestController
@RequiredArgsConstructor
public class EndpointRestControllerAdvice extends ResponseEntityExceptionHandler implements ErrorController {

    private final EndpointExceptionResolver exceptionResolver;

    /**
     * @see org.springframework.data.rest.webmvc.RepositoryRestExceptionHandler
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public void handleAndThrow(final WebRequest request, final ResourceNotFoundException cause) {
        // Do NOT handle here
        throw cause;
    }

    @ExceptionHandler(ETagDoesntMatchException.class)
    public ResponseEntity<Object> handlePreconditionFailed(final WebRequest request, final ETagDoesntMatchException cause) {
        final var status = HttpStatus.PRECONDITION_FAILED;
        final var error = new ResponseStatusException(status, cause.getMessage(), cause);
        error.setDetail(String.format("%s is outdated. Please reload content.", cause.getBean()));
        return handleErrorResponseException(error, error.getHeaders(), error.getStatusCode(), request);
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Object> handleRestClientResponse(final WebRequest request, final RestClientResponseException cause) {
        final var status = cause.getStatusCode();
        final var error = new ResponseStatusException(status, cause.getMessage(), cause);
        return handleErrorResponseException(error, error.getHeaders(), error.getStatusCode(), request);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> handle(final WebRequest request, final Exception cause) {
        final var status = exceptionResolver.resolveStatus(cause);
        final var error = new ResponseStatusException(status, cause.getMessage(), cause);
        return handleErrorResponseException(error, error.getHeaders(), error.getStatusCode(), request);
    }

    /**
     * @see org.springframework.boot.webmvc.autoconfigure.error.BasicErrorController
     */
    @RequestMapping("${server.error.path:/error}")
    public ResponseEntity<Object> error(final WebRequest request, final HttpServletResponse response) {
        final var status = exceptionResolver.resolveStatus(response);
        final var cause = exceptionResolver.resolveCause(request);
        final var error = new ResponseStatusException(status, cause);
        return handleErrorResponseException(error, error.getHeaders(), error.getStatusCode(), request);
    }

    @Override
    protected ResponseEntity<Object> createResponseEntity(final @Nullable Object body, final HttpHeaders headers, final HttpStatusCode statusCode, final WebRequest request) {
        log.error(request.getDescription(false));
        if (body instanceof ProblemDetail problem && problem.getInstance() == null && request instanceof ServletWebRequest servletRequest) {
            problem.setInstance(URI.create(servletRequest.getRequest().getRequestURI()));
        }
        return ResponseEntity
                .status(statusCode)
                .headers(headers)
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}
