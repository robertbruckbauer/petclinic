package esy.gateway.retail;

import esy.dto.retail.*;
import esy.rest.OpenApiRestControllerBase;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.UUID;

@RestController
public class RetailController extends OpenApiRestControllerBase implements RetailApi {

    private static final String API_SALE_PATH = "/api/sale";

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
            mutation AttachInvoice($saleId: ID!, $input: AttachInvoiceInput!) {
              attachInvoice(saleId: $saleId, input: $input) {
                saleId
                recipientId
              }
            }
            """;

    public RetailController(
            final RestClient backend,
            final ObjectMapper objectMapper) {
        super(backend, objectMapper);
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
                Map.of("saleId", saleId, "input", attachInvoiceInput),
                "attachInvoice",
                AttachInvoicePayload.class));
    }

    @Override
    public ResponseEntity<CancelSalePayload> cancelSale(final UUID saleId) {
        executePatch(request -> request
                .uri(API_SALE_PATH + "/{id}", saleId)
                .contentType(MediaType.parseMediaType("application/merge-patch+json"))
                .body(Map.of("cancelled", true))
                .retrieve()
                .toBodilessEntity());
        return ResponseEntity.ok(new CancelSalePayload(saleId));
    }

    @Override
    public ResponseEntity<QuerySaleByPointOfSalePayload> queryAllSaleByPointOfSale(
            final QuerySaleByPointOfSaleInput querySaleByPointOfSaleInput) {
        return ResponseEntity.ok(executePost(request -> request
                .uri(API_SALE_PATH + "/by-point-of-sale")
                .contentType(MediaType.APPLICATION_JSON)
                .body(querySaleByPointOfSaleInput)
                .retrieve()
                .body(QuerySaleByPointOfSalePayload.class)));
    }

}
