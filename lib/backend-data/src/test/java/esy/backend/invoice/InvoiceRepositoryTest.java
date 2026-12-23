package esy.backend.invoice;

import esy.backend.sale.SaleRepository;
import esy.backend.contact.ContactRepository;
import esy.api.invoice.Invoice;
import esy.api.invoice.QInvoice;
import esy.rest.JsonJpaBuilder;
import esy.spring.RepositoryTest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class InvoiceRepositoryTest {

    private static final UUID INVOICE_ID = UUID.fromString("a644f721-a001-e347-16db-0ad486f7d597");
    private static final UUID SALE_ID = UUID.fromString("26100ce6-a001-7783-7705-e8b7dd5a5258");
    static final UUID RECIPIENT_ID = UUID.fromString("22b57b9d-a001-1e47-555c-486f8862d91f");

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ContactRepository contactRepository;

    static Invoice createWithTitle(final String title) {
        return JsonJpaBuilder.of(Invoice.class)
                .setValue(QInvoice.invoice.title, title)
                .build();
    }

    @Test
    void findInvoiceNoElement() {
        assertEquals(0, invoiceRepository.count());
        assertTrue(invoiceRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(invoiceRepository.existsById(entityId));
        assertFalse(invoiceRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void findInvoice() {
        assertEquals(2, invoiceRepository.count());
        final var allEntity = invoiceRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(invoiceRepository.existsById(entityId));
        assertTrue(invoiceRepository.findById(entityId).isPresent());
        final var invoice = invoiceRepository.findOne(QInvoice.invoice.title.eq("2026-0001")).orElseThrow();
        assertEquals(INVOICE_ID, invoice.getId());
        assertEquals(SALE_ID, invoice.getSale().getId());
        assertEquals(RECIPIENT_ID, invoice.getRecipient().getId());
        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        assertEquals(INVOICE_ID, sale.getInvoice().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void findInvoiceRecipientShared() {
        final var allInvoice = invoiceRepository.findAll();
        assertEquals(2, allInvoice.size());
        assertEquals(RECIPIENT_ID, allInvoice.get(0).getRecipient().getId());
        assertEquals(RECIPIENT_ID, allInvoice.get(1).getRecipient().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void saveInvoice() {
        final var entity0 = createWithTitle("2026-0003");
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());
        assertNull(entity0.getSale());
        assertNull(entity0.getRecipient());

        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        final var recipient = contactRepository.findById(RECIPIENT_ID).orElseThrow();
        final var entity1 = invoiceRepository.saveAndFlush(entity0.setSale(sale).setRecipient(recipient));
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertTrue(entity1.isEqual(entity0));
        assertEquals(SALE_ID, entity1.getSale().getId());
        assertEquals(RECIPIENT_ID, entity1.getRecipient().getId());
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql", "/sql/invoice.sql"})
    void saveInvoiceUniqueConstraint() {
        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        final var recipient = contactRepository.findById(RECIPIENT_ID).orElseThrow();
        final var entity = createWithTitle("2026-0003").setSale(sale).setRecipient(recipient);
        assertThrows(DataIntegrityViolationException.class, () -> invoiceRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void saveInvoiceNotNullConstraint(final String title) {
        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        final var recipient = contactRepository.findById(RECIPIENT_ID).orElseThrow();
        final var entity = createWithTitle(title).setSale(sale).setRecipient(recipient);
        assertThrows(ConstraintViolationException.class, () -> invoiceRepository.saveAndFlush(entity));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void saveInvoiceSaleNotNullConstraint() {
        final var recipient = contactRepository.findById(RECIPIENT_ID).orElseThrow();
        final var entity = createWithTitle("2026-0003").setRecipient(recipient);
        assertThrows(RuntimeException.class, () -> invoiceRepository.saveAndFlush(entity));
    }

    @Test
    @Sql({"/sql/contact.sql", "/sql/location.sql", "/sql/sale.sql"})
    void saveInvoiceRecipientNotNullConstraint() {
        final var sale = saleRepository.findById(SALE_ID).orElseThrow();
        final var entity = createWithTitle("2026-0003").setSale(sale);
        assertThrows(RuntimeException.class, () -> invoiceRepository.saveAndFlush(entity));
    }
}
