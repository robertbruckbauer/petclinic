package esy.backend.sale;

import esy.spring.RestApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static esy.backend.EndpointAware.API_SALE;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RestApiTest
class SaleQueryApiTest {

    private static final String BY_POINT_OF_SALE = API_SALE + "/by-point-of-sale";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void postApiSaleByPointOfSaleNoElement() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow")
                        .isArray())
                .andExpect(jsonPath("$.allRow[0]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void postApiSaleByPointOfSale() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[0].pointOfSale")
                        .value("POS-A"))
                .andExpect(jsonPath("$.allRow[0].invoiceStatus")
                        .value(1))
                .andExpect(jsonPath("$.allRow[0].orderCount")
                        .value(1))
                .andExpect(jsonPath("$.allRow[0].saleCount")
                        .doesNotExist())
                .andExpect(jsonPath("$.allRow[0].totalAmount")
                        .value(3))
                .andExpect(jsonPath("$.allRow[1].pointOfSale")
                        .value("POS-B"))
                .andExpect(jsonPath("$.allRow[1].orderCount")
                        .value(1))
                .andExpect(jsonPath("$.allRow[1].totalAmount")
                        .value(3))
                .andExpect(jsonPath("$.allRow[2].pointOfSale")
                        .value("POS-C"))
                .andExpect(jsonPath("$.allRow[2].orderCount")
                        .value(1))
                .andExpect(jsonPath("$.allRow[2].totalAmount")
                        .value(0))
                .andExpect(jsonPath("$.allRow[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void postApiSaleByPointOfSaleFilteredByPointOfSale() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{\"pointOfSaleExternalId\": \"POS-B\"}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[0].pointOfSale")
                        .value("POS-B"))
                .andExpect(jsonPath("$.allRow[0].totalAmount")
                        .value(3))
                .andExpect(jsonPath("$.allRow[1]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void postApiSaleByPointOfSaleFilteredByInvoiceStatusNone() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{\"invoiceStatus\": 1}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[2].pointOfSale")
                        .value("POS-C"))
                .andExpect(jsonPath("$.allRow[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql"})
    void postApiSaleByPointOfSaleFilteredByInvoiceStatusInvoicedWithoutInvoice() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{\"invoiceStatus\": 0}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[0]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql", "/sql/invoice.sql"})
    void postApiSaleByPointOfSaleWithInvoice() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[0].pointOfSale")
                        .value("POS-A"))
                .andExpect(jsonPath("$.allRow[0].invoiceStatus")
                        .value(0))
                .andExpect(jsonPath("$.allRow[0].orderCount")
                        .value(1))
                .andExpect(jsonPath("$.allRow[0].totalAmount")
                        .value(3))
                .andExpect(jsonPath("$.allRow[1].pointOfSale")
                        .value("POS-B"))
                .andExpect(jsonPath("$.allRow[1].invoiceStatus")
                        .value(0))
                .andExpect(jsonPath("$.allRow[2].pointOfSale")
                        .value("POS-C"))
                .andExpect(jsonPath("$.allRow[2].invoiceStatus")
                        .value(1))
                .andExpect(jsonPath("$.allRow[2].totalAmount")
                        .value(0))
                .andExpect(jsonPath("$.allRow[3]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql", "/sql/invoice.sql"})
    @Sql(statements = "INSERT INTO sale (id, external_id, cancelled, price_total_value, price_total_currency, customer_id, point_of_sale_id) "
            + "VALUES ('26100ce6-d001-7783-7705-e8b7dd5a5258', 'D4', 'F', 0.00, 'EUR', "
            + "'22b57b9d-a001-1e47-555c-486f8862d91f', 'a2c32479-a001-06e4-161d-9a0e2228173b')")
    void postApiSaleByPointOfSaleSplitsByInvoicePresence() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{\"pointOfSaleExternalId\": \"POS-A\"}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[0].pointOfSale")
                        .value("POS-A"))
                .andExpect(jsonPath("$.allRow[0].invoiceStatus")
                        .value(0))
                .andExpect(jsonPath("$.allRow[0].orderCount")
                        .value(1))
                .andExpect(jsonPath("$.allRow[0].totalAmount")
                        .value(3))
                .andExpect(jsonPath("$.allRow[1].pointOfSale")
                        .value("POS-A"))
                .andExpect(jsonPath("$.allRow[1].invoiceStatus")
                        .value(1))
                .andExpect(jsonPath("$.allRow[1].orderCount")
                        .value(1))
                .andExpect(jsonPath("$.allRow[1].totalAmount")
                        .value(0))
                .andExpect(jsonPath("$.allRow[2]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql", "/sql/invoice.sql"})
    void postApiSaleByPointOfSaleFilteredByInvoiceStatusInvoiced() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{\"invoiceStatus\": 0}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[0].pointOfSale")
                        .value("POS-A"))
                .andExpect(jsonPath("$.allRow[0].invoiceStatus")
                        .value(0))
                .andExpect(jsonPath("$.allRow[1].pointOfSale")
                        .value("POS-B"))
                .andExpect(jsonPath("$.allRow[2]")
                        .doesNotExist());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/product.sql", "/sql/invoice.sql"})
    void postApiSaleByPointOfSaleFilteredByInvoiceStatusNoneWithInvoice() throws Exception {
        mockMvc.perform(post(BY_POINT_OF_SALE)
                        .content("{\"invoiceStatus\": 1}")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status()
                        .isOk())
                .andExpect(jsonPath("$.allRow[0].pointOfSale")
                        .value("POS-C"))
                .andExpect(jsonPath("$.allRow[0].invoiceStatus")
                        .value(1))
                .andExpect(jsonPath("$.allRow[1]")
                        .doesNotExist());
    }
}