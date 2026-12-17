package esy.app.office;

import esy.api.office.Contact;
import esy.api.retail.Invoice;
import esy.api.office.QContact;
import esy.api.retail.QInvoice;
import esy.api.shared.Address;
import esy.app.retail.AttachInvoiceInput;
import esy.app.retail.AttachInvoicePayload;
import esy.app.retail.AttachInvoiceRecipientInput;
import esy.app.retail.InvoiceRepository;
import esy.app.retail.SaleRepository;
import esy.rest.JsonJpaBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final SaleRepository saleRepository;
    private final ContactRepository contactRepository;

    public AttachInvoicePayload attachInvoice(final AttachInvoiceInput input) {
        final var sale = saleRepository.findById(input.saleId())
                .orElseThrow(() -> new NoSuchElementException("Sale not found: " + input.saleId()));
        if (sale.getInvoice() != null) {
            throw new IllegalStateException("Sale already has an invoice: " + input.saleId());
        }
        final var recipient = resolveRecipient(input.recipient());
        final var invoice = invoiceRepository.saveAndFlush(JsonJpaBuilder.of(Invoice.class)
                .setValue(QInvoice.invoice.title, input.title())
                .build()
                .setSale(sale)
                .setRecipient(recipient)
                .verify());
        return new AttachInvoicePayload(invoice, recipient);
    }

    /**
     * Rejects an invoice whose sale already has another invoice, so REST maps it to 409 Conflict
     * even when the unique constraint is not flushed yet.
     */
    public void verifySaleHasNoOtherInvoice(final Invoice invoice) {
        final var sale = invoice.getSale();
        if (sale != null && invoiceRepository.exists(QInvoice.invoice.sale.id.eq(sale.getId())
                .and(QInvoice.invoice.id.ne(invoice.getId())))) {
            throw new DataIntegrityViolationException("Sale already has an invoice: " + sale.getId());
        }
    }
    private Contact resolveRecipient(final AttachInvoiceRecipientInput input) {
        if (input.id() != null) {
            return contactRepository.findById(input.id())
                    .orElseThrow(() -> new NoSuchElementException("Contact not found: " + input.id()));
        }
        return contactRepository.saveAndFlush(JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, input.name())
                .build()
                .setTitle(input.title())
                .setAddress(Address.of(input.address(), '|'))
                .verify());
    }
}
