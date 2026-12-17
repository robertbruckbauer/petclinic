package esy.app.retail;

import esy.api.office.Contact;
import esy.api.retail.Invoice;

public record AttachInvoicePayload(Invoice invoice, Contact recipient) {
}
