package esy.app.invoice;

import java.util.UUID;

public record AttachInvoiceInput(
        UUID saleId,
        String title,
        AttachInvoiceRecipientInput recipient) {
}
