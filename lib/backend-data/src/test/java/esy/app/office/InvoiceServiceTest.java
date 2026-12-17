package esy.app.office;

import com.querydsl.core.types.Predicate;
import esy.api.office.Contact;
import esy.api.retail.Invoice;
import esy.api.office.Location;
import esy.api.office.QContact;
import esy.api.retail.QInvoice;
import esy.api.office.QLocation;
import esy.api.retail.QSale;
import esy.api.retail.Sale;
import esy.app.retail.AttachInvoiceInput;
import esy.app.retail.AttachInvoiceRecipientInput;
import esy.app.retail.InvoiceRepository;
import esy.app.retail.SaleRepository;
import esy.rest.JsonJpaBuilder;
import esy.spring.MockitoTest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@MockitoTest
class InvoiceServiceTest {

    static final UUID SALE_ID = UUID.fromString("26100ce6-a001-7783-7705-e8b7dd5a5258");
    static final UUID CONTACT_ID = UUID.fromString("22b57b9d-a001-1e47-555c-486f8862d91f");
    static final UUID LOCATION_ID = UUID.fromString("a2c32479-a001-06e4-161d-9a0e2228173b");

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ContactRepository contactRepository;

    @InjectMocks
    private InvoiceService invoiceService;

    static Contact createContact() {
        return JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.id, CONTACT_ID)
                .setValue(QContact.contact.name, "Max Mustermann")
                .setValue(QContact.contact.title, "Dr.")
                .build();
    }

    static Sale createSale() {
        final var pointOfSale = JsonJpaBuilder.of(Location.class)
                .setValue(QLocation.location.id, LOCATION_ID)
                .setValue(QLocation.location.externalId, "POS-A")
                .build();
        return JsonJpaBuilder.of(Sale.class)
                .setValue(QSale.sale.id, SALE_ID)
                .setValue(QSale.sale.externalId, "A1")
                .build()
                .setCustomer(createContact())
                .setPointOfSale(pointOfSale);
    }

    static Invoice createInvoice(final Sale sale, final Contact recipient) {
        return JsonJpaBuilder.of(Invoice.class)
                .setValue(QInvoice.invoice.title, "2026-0001")
                .build()
                .setSale(sale)
                .setRecipient(recipient);
    }

    @Test
    void attachInvoiceWithExistingRecipient() {
        final var sale = createSale();
        final var recipient = createContact();
        final var invoice = createInvoice(sale, recipient);
        when(saleRepository.findById(SALE_ID)).thenReturn(Optional.of(sale));
        when(contactRepository.findById(CONTACT_ID)).thenReturn(Optional.of(recipient));
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenReturn(invoice);

        final var payload = invoiceService.attachInvoice(new AttachInvoiceInput(
                SALE_ID,
                "2026-0001",
                new AttachInvoiceRecipientInput(CONTACT_ID, null, null, "Ignored|1|X|Y")));

        assertSame(invoice, payload.invoice());
        assertSame(recipient, payload.recipient());
        verify(contactRepository, never()).saveAndFlush(any(Contact.class));
        final var invoiceCaptor = ArgumentCaptor.forClass(Invoice.class);
        verify(invoiceRepository).saveAndFlush(invoiceCaptor.capture());
        assertEquals("2026-0001", invoiceCaptor.getValue().getTitle());
        assertSame(sale, invoiceCaptor.getValue().getSale());
        assertSame(recipient, invoiceCaptor.getValue().getRecipient());
    }

    @Test
    void attachInvoiceCreatesRecipientWhenIdAbsent() {
        final var sale = createSale();
        final var recipient = createContact();
        final var invoice = createInvoice(sale, recipient);
        when(saleRepository.findById(SALE_ID)).thenReturn(Optional.of(sale));
        when(contactRepository.saveAndFlush(any(Contact.class))).thenReturn(recipient);
        when(invoiceRepository.saveAndFlush(any(Invoice.class))).thenReturn(invoice);

        final var payload = invoiceService.attachInvoice(new AttachInvoiceInput(
                SALE_ID,
                "2026-0001",
                new AttachInvoiceRecipientInput(null, "Mia Musterfrau", "Mag.", "Nebenstrasse 2|1010|Wien|AT")));

        assertSame(invoice, payload.invoice());
        assertSame(recipient, payload.recipient());
        final var contactCaptor = ArgumentCaptor.forClass(Contact.class);
        verify(contactRepository).saveAndFlush(contactCaptor.capture());
        assertEquals("Mia Musterfrau", contactCaptor.getValue().getName());
        assertEquals("Mag.", contactCaptor.getValue().getTitle());
        assertEquals("Nebenstrasse 2", contactCaptor.getValue().getAddress().getStreet());
        assertEquals("1010", contactCaptor.getValue().getAddress().getZip());
        assertEquals("Wien", contactCaptor.getValue().getAddress().getCity());
        assertEquals("AT", contactCaptor.getValue().getAddress().getCountry());
        verify(contactRepository, never()).findById(any(UUID.class));
    }

    @Test
    void attachInvoiceUnknownSale() {
        when(saleRepository.findById(SALE_ID)).thenReturn(Optional.empty());
        final var input = new AttachInvoiceInput(SALE_ID, "2026-0001",
                new AttachInvoiceRecipientInput(CONTACT_ID, null, null, null));

        assertThrows(NoSuchElementException.class, () -> invoiceService.attachInvoice(input));
        verify(invoiceRepository, never()).saveAndFlush(any(Invoice.class));
    }

    @Test
    void attachInvoiceSaleAlreadyInvoiced() {
        final var sale = spy(createSale());
        when(sale.getInvoice()).thenReturn(createInvoice(sale, createContact()));
        when(saleRepository.findById(SALE_ID)).thenReturn(Optional.of(sale));
        final var input = new AttachInvoiceInput(SALE_ID, "2026-0001",
                new AttachInvoiceRecipientInput(CONTACT_ID, null, null, null));

        assertThrows(IllegalStateException.class, () -> invoiceService.attachInvoice(input));
        verify(contactRepository, never()).saveAndFlush(any(Contact.class));
        verify(invoiceRepository, never()).saveAndFlush(any(Invoice.class));
    }

    @Test
    void attachInvoiceUnknownRecipient() {
        final var recipientId = UUID.randomUUID();
        when(saleRepository.findById(SALE_ID)).thenReturn(Optional.of(createSale()));
        when(contactRepository.findById(recipientId)).thenReturn(Optional.empty());
        final var input = new AttachInvoiceInput(SALE_ID, "2026-0001",
                new AttachInvoiceRecipientInput(recipientId, "Ignored", null, null));

        assertThrows(NoSuchElementException.class, () -> invoiceService.attachInvoice(input));
        verify(invoiceRepository, never()).saveAndFlush(any(Invoice.class));
    }

    @Test
    void attachInvoiceBlankRecipientName() {
        when(saleRepository.findById(SALE_ID)).thenReturn(Optional.of(createSale()));
        final var input = new AttachInvoiceInput(SALE_ID, "2026-0001",
                new AttachInvoiceRecipientInput(null, " ", null, null));

        assertThrows(IllegalArgumentException.class, () -> invoiceService.attachInvoice(input));
        verify(contactRepository, never()).saveAndFlush(any(Contact.class));
        verify(invoiceRepository, never()).saveAndFlush(any(Invoice.class));
    }

    @Test
    void attachInvoiceBlankTitle() {
        final var recipient = createContact();
        when(saleRepository.findById(SALE_ID)).thenReturn(Optional.of(createSale()));
        when(contactRepository.findById(CONTACT_ID)).thenReturn(Optional.of(recipient));
        final var input = new AttachInvoiceInput(SALE_ID, " ",
                new AttachInvoiceRecipientInput(CONTACT_ID, null, null, null));

        assertThrows(IllegalArgumentException.class, () -> invoiceService.attachInvoice(input));
        verify(invoiceRepository, never()).saveAndFlush(any(Invoice.class));
    }

    @Test
    void verifySaleHasNoOtherInvoice() {
        final var invoice = createInvoice(createSale(), createContact());
        when(invoiceRepository.exists(any(Predicate.class))).thenReturn(false);

        assertDoesNotThrow(() -> invoiceService.verifySaleHasNoOtherInvoice(invoice));
    }

    @Test
    void verifySaleHasNoOtherInvoiceConflict() {
        final var invoice = createInvoice(createSale(), createContact());
        when(invoiceRepository.exists(any(Predicate.class))).thenReturn(true);

        assertThrows(DataIntegrityViolationException.class, () -> invoiceService.verifySaleHasNoOtherInvoice(invoice));
    }
}