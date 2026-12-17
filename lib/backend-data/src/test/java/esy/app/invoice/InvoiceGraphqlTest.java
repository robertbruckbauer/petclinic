package esy.app.invoice;

import esy.app.contact.ContactRepository;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

@GraphqlTest
class InvoiceGraphqlTest {

    static final String SALE_ID = "26100ce6-a001-7783-7705-e8b7dd5a5258";
    static final String SALE_EMPTY_ID = "26100ce6-c001-7783-7705-e8b7dd5a5258";
    static final String RECIPIENT_ID = "22b57b9d-a001-1e47-555c-486f8862d91f";

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void mutationAttachInvoice() {
        final var data = graphQlTester.document(attachInvoice(
                        SALE_EMPTY_ID,
                        "2026-0003",
                        recipient -> recipient
                                .setValue("name", "Anna Neu")
                                .setValue("title", "Dr.")
                                .setValue("address", "Hauptstrasse 1|5020|Salzburg|AT")))
                .execute();
        assertNotNull(data);
        data.path("attachInvoice.invoice.title")
                .hasValue()
                .entity(String.class)
                .isEqualTo("2026-0003");
        data.path("attachInvoice.invoice.sale.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(SALE_EMPTY_ID);
        data.path("attachInvoice.invoice.recipient.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Anna Neu");
        data.path("attachInvoice.recipient.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Anna Neu");
        assertEquals(1, invoiceRepository.count());
        assertEquals(4, contactRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void mutationAttachInvoiceExistingRecipient() {
        final var data = graphQlTester.document(attachInvoice(
                        SALE_ID,
                        "2026-0003",
                        recipient -> recipient
                                .setValue("id", UUID.fromString(RECIPIENT_ID))
                                .setValue("name", "Ignored")))
                .execute();
        assertNotNull(data);
        data.path("attachInvoice.recipient.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(RECIPIENT_ID);
        data.path("attachInvoice.recipient.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Max Mustermann");
        assertEquals(1, invoiceRepository.count());
        assertEquals(3, contactRepository.count());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void mutationAttachInvoiceSaleAlreadyInvoiced() {
        assertAttachInvoiceFails(attachInvoice(
                SALE_ID,
                "2026-0003",
                recipient -> recipient.setValue("name", "Anna Neu")));
        assertEquals(2, invoiceRepository.count());
    }

    @Test
    void mutationAttachInvoiceUnknownSale() {
        assertAttachInvoiceFails(attachInvoice(
                SALE_ID,
                "2026-0003",
                recipient -> recipient.setValue("name", "Anna Neu")));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void mutationAttachInvoiceUnknownRecipient() {
        assertAttachInvoiceFails(attachInvoice(
                SALE_EMPTY_ID,
                "2026-0003",
                recipient -> recipient.setValue("id", UUID.randomUUID())));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void mutationAttachInvoiceBlankTitle() {
        assertAttachInvoiceFails(attachInvoice(
                SALE_EMPTY_ID,
                " ",
                recipient -> recipient.setValue("name", "Anna Neu")));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void mutationAttachInvoiceBlankRecipientName() {
        assertAttachInvoiceFails(attachInvoice(
                SALE_EMPTY_ID,
                "2026-0003",
                recipient -> recipient.setValue("name", "")));
    }

    @Test
    void noRootQueryForInvoice() {
        for (final var query : new String[]{"countInvoice", "allInvoice"}) {
            graphQlTester.document(GraphqlBuilder
                            .query(query)
                            .writeJson())
                    .execute()
                    .errors()
                    .satisfy(allError -> assertFalse(allError.isEmpty()));
        }
        graphQlTester.document(GraphqlBuilder
                        .query("invoiceById")
                        .setArgument("id", UUID.randomUUID())
                        .addField("id")
                        .writeJson())
                .execute()
                .errors()
                .satisfy(allError -> assertFalse(allError.isEmpty()));
    }

    private static String attachInvoice(
            final String saleId,
            final String title,
            final Consumer<GraphqlBuilder.InputBuilder> recipient) {
        return GraphqlBuilder
                .mutation("attachInvoice")
                .setArgument("input", input -> input
                        .setValue("saleId", UUID.fromString(saleId))
                        .setValue("title", title)
                        .setObject("recipient", recipient))
                .addField("invoice", invoice -> invoice
                        .addField("id")
                        .addField("title")
                        .addField("sale", sale -> sale
                                .addField("id"))
                        .addField("recipient", contact -> contact
                                .addField("name")))
                .addField("recipient", contact -> contact
                        .addField("id")
                        .addField("name"))
                .writeJson();
    }

    private void assertAttachInvoiceFails(final String document) {
        graphQlTester.document(document)
                .execute()
                .errors()
                .satisfy(allError -> assertFalse(allError.isEmpty()));
    }
}
