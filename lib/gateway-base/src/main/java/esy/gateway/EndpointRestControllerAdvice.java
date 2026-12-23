package esy.gateway;

import esy.rest.OpenApiRestControllerBase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice(assignableTypes = OpenApiRestControllerBase.class)
public class EndpointRestControllerAdvice {

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Void> forwardBackendStatus(final RestClientResponseException exception) {
        return ResponseEntity.status(exception.getStatusCode()).build();
    }
}
