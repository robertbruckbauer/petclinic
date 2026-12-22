package esy.gateway.retail;

import com.sun.net.httpserver.HttpServer;
import esy.dto.retail.AttachInvoiceInput;
import esy.dto.retail.AttachInvoiceRecipientInput;
import esy.dto.retail.CreateSaleInput;
import esy.dto.retail.QuerySaleByPointOfSaleInput;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RetailControllerTest {

    @Test
    void serverBackendBaseUrlSelectsBackend() throws IOException {
        final var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/sale/by-point-of-sale", exchange -> {
            final var responseBytes = "{\"allRow\":[]}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });
        server.start();

        try (final var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new SystemEnvironmentPropertySource(
                    "testEnvironment",
                    Map.of("SERVER_BACKEND_BASE_URL", "http://127.0.0.1:" + server.getAddress().getPort())));
            context.registerBean(ObjectMapper.class, () -> JsonMapper.builder().build());
            context.registerBean(RetailController.class);
            context.refresh();

            final var response = context.getBean(RetailController.class)
                    .queryAllSaleByPointOfSale(new QuerySaleByPointOfSaleInput());
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void retailRoutesBindSaleIdAndReturnSharedPayloads() throws Exception {
        final var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        final var saleId = UUID.randomUUID();
        final var recipientId = UUID.randomUUID();
        final var ifMatch = new AtomicReference<String>();
        final var graphqlRequest = new AtomicReference<String>();
        server.createContext("/graphql", exchange -> {
            final var requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            graphqlRequest.set(requestBody);
            final var responseBody = requestBody.contains("attachInvoice")
                    ? """
                            {"data":{"attachInvoice":{"saleId":"%s","recipientId":"%s"}}}
                            """.formatted(saleId, recipientId)
                    : """
                            {"data":{"createSale":{"saleId":"%s","contactId":"%s","pointOfSaleId":"%s"}}}
                            """.formatted(saleId, recipientId, recipientId);
            final var responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });
        server.createContext("/api/sale/" + saleId, exchange -> {
            ifMatch.set(exchange.getRequestHeaders().getFirst("If-Match"));
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });
        server.createContext("/api/sale/by-point-of-sale", exchange -> {
            final var responseBytes = "{\"allRow\":[]}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });
        server.start();

        try {
            final var controller = new RetailController(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    JsonMapper.builder().build());
            final var mvc = MockMvcBuilders.standaloneSetup(controller).build();

            mvc.perform(post("/retail/sale")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"externalId":"Sale-1","customer":{"name":"Pat"},
                                     "pointOfSale":{"externalId":"POS"},"allProduct":[]}
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.saleId").value(saleId.toString()))
                    .andExpect(jsonPath("$.orderId").doesNotExist());

            mvc.perform(post("/retail/sale/{saleId}/invoice", saleId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"title":"Invoice","recipient":{"name":"Pat"}}
                                    """))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.saleId").value(saleId.toString()))
                    .andExpect(jsonPath("$.recipientId").value(recipientId.toString()))
                    .andExpect(jsonPath("$.orderId").doesNotExist());
            assertTrue(graphqlRequest.get().contains("\"orderId\":\"" + saleId + "\""));

            mvc.perform(post("/retail/sale/{saleId}/cancel", saleId).header("If-Match", "\"1\""))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(saleId.toString()));
            assertEquals("\"1\"", ifMatch.get());

            mvc.perform(post("/retail/sale/by-point-of-sale")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.allRow").isEmpty());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void queryAllSaleByPointOfSaleReturnsBackendDto() throws IOException {
        final var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        final var requestMethod = new AtomicReference<String>();
        final var requestPath = new AtomicReference<String>();
        server.createContext("/api/sale/by-point-of-sale", exchange -> {
            requestMethod.set(exchange.getRequestMethod());
            requestPath.set(exchange.getRequestURI().getPath());
            final var responseBody = """
                    {"allRow":[{"pointOfSale":"POS-A","invoiceStatus":1,"orderCount":2,"totalAmount":30}]}
                    """;
            final var responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });
        server.start();

        try {
            final var controller = new RetailController(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    JsonMapper.builder().build());
            final var response = controller.queryAllSaleByPointOfSale(new QuerySaleByPointOfSaleInput());
            final var payload = response.getBody();

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(payload);
            assertEquals(1, payload.getAllRow().size());
            assertEquals("POS-A", payload.getAllRow().getFirst().getPointOfSale());
            assertEquals(1, payload.getAllRow().getFirst().getInvoiceStatus().getValue());
            assertEquals(2L, payload.getAllRow().getFirst().getOrderCount());
            assertEquals(30L, payload.getAllRow().getFirst().getTotalAmount());
            assertEquals("POST", requestMethod.get());
            assertEquals("/api/sale/by-point-of-sale", requestPath.get());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void createSaleMapsBackendPayloadToSharedDto() throws IOException {
        final var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        final var requestBody = new AtomicReference<String>();
        final var orderId = UUID.randomUUID();
        final var contactId = UUID.randomUUID();
        final var pointOfSaleId = UUID.randomUUID();
        server.createContext("/graphql", exchange -> {
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            final var responseBody = """
                    {"data":{"createSale":{"saleId":"%s","contactId":"%s","pointOfSaleId":"%s"}}}
                    """.formatted(orderId, contactId, pointOfSaleId);
            final var responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });
        server.start();

        try {
            final var controller = new RetailController(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    JsonMapper.builder().build());
            final var response = controller.createSale(new CreateSaleInput().externalId("Order-1"));
            final var payload = response.getBody();

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(payload);
            assertEquals(orderId, payload.getSaleId());
            assertEquals(contactId, payload.getContactId());
            assertEquals(pointOfSaleId, payload.getPointOfSaleId());
            assertTrue(requestBody.get().contains("mutation CreateSale($input: CreateSaleInput!)"));
            assertTrue(requestBody.get().contains("createSale(input: $input)"));
            assertTrue(requestBody.get().contains("\"externalId\":\"Order-1\""));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void attachInvoiceUsesSaleIdFromPathAndReturnsRecipientId() throws IOException {
        final var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        final var requestMethod = new AtomicReference<String>();
        final var requestBody = new AtomicReference<String>();
        final var orderId = UUID.randomUUID();
        final var recipientId = UUID.randomUUID();
        server.createContext("/graphql", exchange -> {
            requestMethod.set(exchange.getRequestMethod());
            requestBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            final var responseBody = """
                    {"data":{"attachInvoice":{"saleId":"%s","recipientId":"%s"}}}
                    """.formatted(orderId, recipientId);
            final var responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });
        server.start();

        try {
            final var controller = new RetailController(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    JsonMapper.builder().build());
            final var recipient = new AttachInvoiceRecipientInput().name("Pat").address("Street");
            final var input = new AttachInvoiceInput("Invoice", recipient);

            final var response = controller.attachInvoice(orderId, input);
            final var payload = response.getBody();

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(payload);
            assertEquals(orderId, payload.getSaleId());
            assertEquals(recipientId, payload.getRecipientId());
            assertEquals("POST", requestMethod.get());
            assertTrue(requestBody.get().contains("\"orderId\":\"" + orderId + "\""));
            assertTrue(requestBody.get().contains("attachInvoice(orderId: $orderId, input: $input)"));
            assertTrue(requestBody.get().contains("\"title\":\"Invoice\""));
            assertTrue(requestBody.get().contains("\"name\":\"Pat\""));
        } finally {
            server.stop(0);
        }
    }
}
