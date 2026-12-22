package esy.gateway.retail;

import esy.dto.retail.*;
import esy.gateway.api.retail.RetailApi;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

@RestController
public class RetailController implements RetailApi {

    private static final String API_SALE_PATH = "/api/sale";

    private static final String GRAPHQL_PATH = "/graphql";
    private static final String CREATE_SALE_MUTATION = """
            mutation CreateSale($input: CreateSaleInput!) {
              createSale(input: $input) {
                saleId
                contactId
                pointOfSaleId
              }
            }
            """;
    private static final String ATTACH_INVOICE_MUTATION = """
            mutation AttachInvoice($orderId: ID!, $input: AttachInvoiceInput!) {
              attachInvoice(orderId: $orderId, input: $input) {
                saleId
                recipientId
              }
            }
            """;

    private final RestClient backend;
    private final ObjectMapper objectMapper;

    public RetailController(@Value("${server.backend.base-url}") final String backendBaseUrl, final ObjectMapper objectMapper) {
        this.backend = RestClient.create(backendBaseUrl);
        this.objectMapper = objectMapper;
    }

    @Override
    public ResponseEntity<CreateSalePayload> createSale(final CreateSaleInput createSaleInput) {
        return ResponseEntity.ok(executeGraphQlMutation(
                CREATE_SALE_MUTATION,
                Map.of("input", createSaleInput),
                "createSale",
                CreateSalePayload.class));
    }

    @Override
    public ResponseEntity<AttachInvoicePayload> attachInvoice(
            final UUID saleId,
            final AttachInvoiceInput attachInvoiceInput) {
        return ResponseEntity.ok(executeGraphQlMutation(
                ATTACH_INVOICE_MUTATION,
                Map.of("orderId", saleId, "input", attachInvoiceInput),
                "attachInvoice",
                AttachInvoicePayload.class));
    }

    @Override
    public ResponseEntity<CancelSalePayload> cancelSale(final UUID saleId, final String ifMatch) {
        backend.patch()
                .uri(API_SALE_PATH + "/{id}", saleId)
                .header("If-Match", ifMatch)
                .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                .body(Map.of("cancelled", true))
                .retrieve()
                .toBodilessEntity();
        return ResponseEntity.ok(new CancelSalePayload(saleId));
    }

    @Override
    public ResponseEntity<QuerySaleByPointOfSalePayload> queryAllSaleByPointOfSale(
            final QuerySaleByPointOfSaleInput querySaleByPointOfSaleInput) {
        return ResponseEntity.ok(backend.post()
                .uri(API_SALE_PATH + "/by-point-of-sale")
                .contentType(MediaType.APPLICATION_JSON)
                .body(querySaleByPointOfSaleInput)
                .retrieve()
                .body(QuerySaleByPointOfSalePayload.class));
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<Void> forwardBackendStatus(final RestClientResponseException exception) {
        return ResponseEntity.status(exception.getStatusCode()).build();
    }

    private <T> T executeGraphQlMutation(
            final String query,
            final Map<String, ?> variables,
            final String fieldName,
            final Class<T> payloadType) {
        final var graphQlResponse = backend.post()
                .uri(GRAPHQL_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("query", query, "variables", variables))
                .retrieve()
                .body(JsonNode.class);
        if (graphQlResponse == null) {
            throw new IllegalStateException("Backend GraphQL response is empty");
        }
        throwForGraphQlErrors(graphQlResponse);

        final var payload = graphQlResponse.path("data").path(fieldName);
        if (!payload.isObject()) {
            throw new IllegalStateException("Backend GraphQL response is missing " + fieldName);
        }
        return objectMapper.treeToValue(payload, payloadType);
    }

    private static void throwForGraphQlErrors(@Nullable final JsonNode response) {
        if (response == null) {
            throw new IllegalStateException("Backend GraphQL response is null");
        }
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
