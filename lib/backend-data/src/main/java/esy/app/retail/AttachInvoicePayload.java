package esy.app.retail;

import esy.api.retail.Contact;
import esy.api.retail.Invoice;

public record AttachInvoicePayload(Invoice invoice, Contact recipient) {
}
