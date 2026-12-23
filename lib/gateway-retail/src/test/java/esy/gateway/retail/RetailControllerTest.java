package esy.gateway.retail;

import esy.dto.retail.AttachInvoiceInput;
import esy.dto.retail.AttachInvoicePayload;
import esy.dto.retail.AttachInvoiceRecipientInput;
import esy.dto.retail.CreateSaleCustomerInput;
import esy.dto.retail.CreateSaleInput;
import esy.dto.retail.CreateSalePayload;
import esy.dto.retail.CreateSalePointOfSaleInput;
import esy.dto.retail.CreateSaleProductInput;
import esy.dto.retail.QuerySaleByPointOfSaleInput;
import esy.dto.retail.QuerySaleByPointOfSalePayload;
import esy.dto.retail.QuerySaleByPointOfSaleRow;
import esy.gateway.EndpointConfiguration;
import esy.gateway.EndpointRestControllerAdvice;
import esy.rest.JsonJpaMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RetailControllerTest {

    private static final String BACKEND_URL = "http://backend.localtest";

    private final UUID saleId = UUID.randomUUID();
    private final UUID contactId = UUID.randomUUID();
    private final UUID pointOfSaleId = UUID.randomUUID();
    private final UUID recipientId = UUID.randomUUID();
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final AnnotationConfigApplicationContext context = createContext(builder);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(context.getBean(RetailController.class))
            .setControllerAdvice(context.getBean(EndpointRestControllerAdvice.class))
            .build();

    private static AnnotationConfigApplicationContext createContext(final RestClient.Builder builder) {
        final var context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().addFirst(new SystemEnvironmentPropertySource(
                "testEnvironment",
                Map.of("SERVER_BACKEND_BASE_URL", BACKEND_URL)));
        context.registerBean(ObjectMapper.class, () -> JsonMapper.builder().build());
        context.registerBean("restClientBuilder", RestClient.Builder.class, () -> builder);
        context.register(EndpointConfiguration.class);
        context.registerBean(EndpointRestControllerAdvice.class);
        context.registerBean(RetailController.class);
        context.refresh();
        return context;
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    @Test
    void createSaleThenQueryAllSaleByPointOfSale() throws Exception {
        expectCreateSale();
        expectQueryAllSaleByPointOfSale(1);
        invokeCreateSale();
        invokeQueryAllSaleByPointOfSale(1);
        server.verify();
    }

    @Test
    void createSaleThenCancelSaleThenQueryAllSaleByPointOfSale() throws Exception {
        expectCreateSale();
        expectCancelSale();
        expectQueryAllSaleByPointOfSale(1);
        invokeCreateSale();
        invokeCancelSale();
        invokeQueryAllSaleByPointOfSale(1);
        server.verify();
    }

    @Test
    void createSaleThenAttachInvoiceThenQueryAllSaleByPointOfSale() throws Exception {
        expectCreateSale();
        expectAttachInvoice();
        expectQueryAllSaleByPointOfSale(0);
        invokeCreateSale();
        invokeAttachInvoice();
        invokeQueryAllSaleByPointOfSale(0);
        server.verify();
    }

    private void expectCreateSale() {
        server.expect(requestTo(BACKEND_URL + "/graphql"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(MockRestRequestMatchers.jsonPath("$.query", containsString("mutation CreateSale")))
                .andRespond(withSuccess(new JsonJpaMapper().writeJson(Map.of(
                        "data", Map.of("createSale", CreateSalePayload.builder()
                                .saleId(saleId)
                                .contactId(contactId)
                                .pointOfSaleId(pointOfSaleId)
                                .build()))),
                        MediaType.APPLICATION_JSON));
    }

    private void invokeCreateSale() throws Exception {
        mvc.perform(post("/retail/sale")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new JsonJpaMapper().writeJson(CreateSaleInput.builder()
                                .externalId("Order-1")
                                .customer(CreateSaleCustomerInput.builder().name("Pat").build())
                                .pointOfSale(CreateSalePointOfSaleInput.builder().externalId("POS-A").build())
                                .allProduct(List.of(CreateSaleProductInput.builder()
                                        .externalId("Product-1")
                                        .amount(30)
                                        .price(BigDecimal.ONE)
                                        .build()))
                                .build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saleId").value(saleId.toString()))
                .andExpect(jsonPath("$.contactId").value(contactId.toString()))
                .andExpect(jsonPath("$.pointOfSaleId").value(pointOfSaleId.toString()));
    }

    private void expectCancelSale() {
        server.expect(requestTo(BACKEND_URL + "/api/sale/" + saleId))
                .andExpect(method(HttpMethod.PATCH))
                .andRespond(withNoContent());
    }

    private void invokeCancelSale() throws Exception {
        mvc.perform(post("/retail/sale/{saleId}/cancel", saleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saleId.toString()));
    }

    private void expectAttachInvoice() {
        server.expect(requestTo(BACKEND_URL + "/graphql"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(MockRestRequestMatchers.jsonPath("$.query", containsString("mutation AttachInvoice")))
                .andRespond(withSuccess(new JsonJpaMapper().writeJson(Map.of(
                        "data", Map.of("attachInvoice", AttachInvoicePayload.builder()
                                .saleId(saleId)
                                .recipientId(recipientId)
                                .build()))),
                        MediaType.APPLICATION_JSON));
    }

    private void invokeAttachInvoice() throws Exception {
        mvc.perform(post("/retail/sale/{saleId}/invoice", saleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new JsonJpaMapper().writeJson(AttachInvoiceInput.builder()
                                .title("Invoice")
                                .recipient(AttachInvoiceRecipientInput.builder().name("Pat").build())
                                .build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saleId").value(saleId.toString()))
                .andExpect(jsonPath("$.recipientId").value(recipientId.toString()));
    }

    private void expectQueryAllSaleByPointOfSale(final int invoiceStatus) {
        server.expect(requestTo(BACKEND_URL + "/api/sale/by-point-of-sale"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(new JsonJpaMapper().writeJson(QuerySaleByPointOfSalePayload.builder()
                        .allRow(List.of(QuerySaleByPointOfSaleRow.builder()
                                .pointOfSale("POS-A")
                                .invoiceStatus(QuerySaleByPointOfSaleRow.InvoiceStatusEnum.fromValue(invoiceStatus))
                                .orderCount(1L)
                                .totalAmount(30L)
                                .build()))
                        .build()), MediaType.APPLICATION_JSON));
    }

    private void invokeQueryAllSaleByPointOfSale(final int invoiceStatus) throws Exception {
        mvc.perform(post("/retail/sale/by-point-of-sale")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new JsonJpaMapper().writeJson(QuerySaleByPointOfSaleInput.builder()
                                .pointOfSaleExternalId("POS-A")
                                .build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allRow.length()").value(1))
                .andExpect(jsonPath("$.allRow[0].pointOfSale").value("POS-A"))
                .andExpect(jsonPath("$.allRow[0].invoiceStatus").value(invoiceStatus))
                .andExpect(jsonPath("$.allRow[0].orderCount").value(1))
                .andExpect(jsonPath("$.allRow[0].totalAmount").value(30));
    }
}
