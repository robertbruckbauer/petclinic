package esy.gateway.retail;

import esy.dto.retail.*;
import esy.spring.OpenApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.MockMvcWebTestClient;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@OpenApiTest
class RetailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RestClient backend;

    @Test
    void createSaleThenQueryAllSaleByPointOfSale() {
        final var saleCount = countEntity("sale");
        final var invoiceCount = countEntity("invoice");
        invokeCreateSale();
        assertSummary(invokeQueryAllSaleByPointOfSale(), saleCount + 1, invoiceCount);
    }

    @Test
    void createSaleThenCancelSaleThenQueryAllSaleByPointOfSale() {
        final var saleCount = countEntity("sale");
        final var invoiceCount = countEntity("invoice");
        final var createSalePayload = invokeCreateSale();
        final var cancelSalePayload = invokeCancelSale(createSalePayload.getSaleId());
        assertEquals(createSalePayload.getSaleId(), cancelSalePayload.getId());
        assertSummary(invokeQueryAllSaleByPointOfSale(), saleCount + 1, invoiceCount);
    }

    @Test
    void createSaleThenAttachInvoiceThenQueryAllSaleByPointOfSale() {
        final var saleCount = countEntity("sale");
        final var invoiceCount = countEntity("invoice");
        final var createSalePayload = invokeCreateSale();
        final var attachInvoicePayload = invokeAttachInvoice(createSalePayload.getSaleId(), createSalePayload.getContactId());
        assertEquals(createSalePayload.getSaleId(), attachInvoicePayload.getSaleId());
        assertEquals(createSalePayload.getContactId(), attachInvoicePayload.getRecipientId());
        assertSummary(invokeQueryAllSaleByPointOfSale(), saleCount + 1, invoiceCount + 1);
    }

    private long countEntity(final String entity) {
        final var response = backend.get().uri("/api/{entity}?size=1", entity)
                .retrieve().body(JsonNode.class);
        assertNotNull(response);
        final var total = response.path("page").path("totalElements");
        assertTrue(total.isIntegralNumber());
        assertTrue(total.canConvertToLong());
        return total.longValue();
    }

    private CreateSalePayload invokeCreateSale() {
        final var uniqueId = UUID.randomUUID().toString();
        final var payload = MockMvcWebTestClient.bindTo(mockMvc).build().post().uri("/retail/sale")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(CreateSaleInput.builder()
                        .externalId("O" + uniqueId)
                        .customer(CreateSaleCustomerInput.builder().name("Pat " + uniqueId).build())
                        .pointOfSale(CreateSalePointOfSaleInput.builder().externalId("L" + uniqueId).build())
                        .allProduct(List.of(CreateSaleProductInput.builder()
                                .externalId("P" + uniqueId)
                                .amount(30)
                                .price(BigDecimal.ONE)
                                .build()))
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(CreateSalePayload.class).returnResult().getResponseBody();
        assertNotNull(payload);
        assertNotNull(payload.getSaleId());
        assertNotNull(payload.getContactId());
        assertNotNull(payload.getPointOfSaleId());
        return payload;
    }

    private CancelSalePayload invokeCancelSale(final UUID saleId) {
        final var payload = MockMvcWebTestClient.bindTo(mockMvc)
                .build()
                .post()
                .uri("/retail/sale/{saleId}/cancel", saleId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CancelSalePayload.class).returnResult().getResponseBody();
        assertNotNull(payload);
        assertEquals(saleId, payload.getId());
        return payload;
    }

    private AttachInvoicePayload invokeAttachInvoice(final UUID saleId, final UUID recipientId) {
        final var payload = MockMvcWebTestClient.bindTo(mockMvc)
                .build()
                .post()
                .uri("/retail/sale/{saleId}/invoice", saleId)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(AttachInvoiceInput.builder()
                        .title("Invoice")
                        .recipient(AttachInvoiceRecipientInput.builder().id(recipientId).build())
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(AttachInvoicePayload.class).returnResult().getResponseBody();
        assertNotNull(payload);
        assertEquals(saleId, payload.getSaleId());
        assertEquals(recipientId, payload.getRecipientId());
        return payload;
    }

    private QuerySaleByPointOfSalePayload invokeQueryAllSaleByPointOfSale() {
        final var payload = MockMvcWebTestClient.bindTo(mockMvc)
                .build()
                .post()
                .uri("/retail/sale/by-point-of-sale")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(QuerySaleByPointOfSaleInput.builder().build())
                .exchange()
                .expectStatus().isOk()
                .expectBody(QuerySaleByPointOfSalePayload.class).returnResult().getResponseBody();
        assertNotNull(payload);
        return payload;
    }

    private void assertSummary(final QuerySaleByPointOfSalePayload payload, final long saleCount, final long invoiceCount) {
        final var allRowInvoiced = payload.getAllRow().stream()
                .filter(row -> row.getInvoiceStatus() == QuerySaleByPointOfSalePayloadRow.InvoiceStatusEnum.NUMBER_0)
                .mapToLong(QuerySaleByPointOfSalePayloadRow::getTotalNumber)
                .sum();
        final var allRowNotInvoiced = payload.getAllRow().stream()
                .filter(row -> row.getInvoiceStatus() == QuerySaleByPointOfSalePayloadRow.InvoiceStatusEnum.NUMBER_1)
                .mapToLong(QuerySaleByPointOfSalePayloadRow::getTotalNumber)
                .sum();
        assertEquals(invoiceCount, allRowInvoiced);
        assertEquals(saleCount - invoiceCount, allRowNotInvoiced);
    }
}
