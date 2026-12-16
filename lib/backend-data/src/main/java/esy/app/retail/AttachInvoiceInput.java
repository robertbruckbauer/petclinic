package esy.app.retail;

import java.util.UUID;

public record AttachInvoiceInput(
        UUID saleId,
        String title,
        AttachInvoiceRecipientInput recipient) {
}
