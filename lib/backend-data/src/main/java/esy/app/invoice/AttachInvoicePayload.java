package esy.app.invoice;

import esy.api.contact.Contact;
import esy.api.invoice.Invoice;

public record AttachInvoicePayload(Invoice invoice, Contact recipient) {
}
