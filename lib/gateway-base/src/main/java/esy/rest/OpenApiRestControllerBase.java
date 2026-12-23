package esy.rest;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.function.Function;

@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class OpenApiRestControllerBase {

    private static final String GRAPHQL_PATH = "/api/graphql";

    private final RestClient backend;
    private final ObjectMapper objectMapper;

    protected <T> @Nullable T executePatch(
            final Function<RestClient.RequestBodyUriSpec, @Nullable T> request) {
        return request.apply(backend.patch());
    }

    protected <T> @Nullable T executePost(
            final Function<RestClient.RequestBodyUriSpec, @Nullable T> request) {
        return request.apply(backend.post());
    }

    protected <T> T executeGraphQlMutation(
            final String query,
            final Map<String, ?> variables,
            final String fieldName,
            final Class<T> payloadType) {
        final var response = executePost(request -> request
                .uri(GRAPHQL_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", query, "variables", variables))
                .retrieve()
                .body(JsonNode.class));
        if (response == null) {
            throw new IllegalStateException("Backend GraphQL response is empty");
        }
        throwForGraphQlErrors(response);
        final var payload = response.path("data").path(fieldName);
        if (!payload.isObject()) {
            throw new IllegalStateException("Backend GraphQL response is missing " + fieldName);
        }
        return objectMapper.treeToValue(payload, payloadType);
    }

    private static void throwForGraphQlErrors(final JsonNode response) {
        final var errors = response.path("errors");
        if (!errors.isArray() || errors.isEmpty()) {
            return;
        }
        final var firstError = errors.get(0);
        final var statusNode = firstError.path("extensions").path("status");
        if (!statusNode.isIntegralNumber() || !statusNode.canConvertToInt()) {
            throw new IllegalStateException("Backend GraphQL error has no HTTP status");
        }
        throw new ResponseStatusException(
                HttpStatusCode.valueOf(statusNode.intValue()),
                firstError.path("message").asString());
    }
}
