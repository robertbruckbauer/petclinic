package esy.backend.invoice;

import esy.api.contact.Contact;
import esy.api.invoice.Invoice;
import esy.api.contact.QContact;
import esy.api.invoice.QInvoice;
import esy.api.shared.Address;
import esy.backend.contact.ContactRepository;
import esy.backend.sale.SaleRepository;
import esy.dto.retail.AttachInvoiceInput;
import esy.dto.retail.AttachInvoicePayload;
import esy.dto.retail.AttachInvoiceRecipientInput;
import esy.rest.JsonJpaBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final SaleRepository saleRepository;
    private final ContactRepository contactRepository;

    public AttachInvoicePayload attachInvoice(final UUID saleId, final AttachInvoiceInput input) {
        final var sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new NoSuchElementException("Sale not found: " + saleId));
        if (sale.getInvoice() != null) {
            throw new IllegalStateException("Sale already has an invoice: " + saleId);
        }
        final var recipient = resolveRecipient(input.getRecipient());
        invoiceRepository.saveAndFlush(JsonJpaBuilder.of(Invoice.class)
                .setValue(QInvoice.invoice.title, input.getTitle())
                .build()
                .setSale(sale)
                .setRecipient(recipient)
                .verify());
        return new AttachInvoicePayload(sale.getId(), recipient.getId());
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
        if (input.getId() != null) {
            return contactRepository.findById(input.getId())
                    .orElseThrow(() -> new NoSuchElementException("Contact not found: " + input.getId()));
        }
        return contactRepository.saveAndFlush(JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, input.getName())
                .build()
                .setTitle(input.getTitle())
                .setAddress(Address.of(input.getAddress(), '|'))
                .verify());
    }
}
