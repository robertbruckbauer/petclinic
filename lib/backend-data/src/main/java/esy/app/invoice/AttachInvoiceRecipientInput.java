package esy.app.invoice;

import org.jspecify.annotations.Nullable;

import java.util.UUID;

public record AttachInvoiceRecipientInput(
        @Nullable UUID id,
        @Nullable String name,
        @Nullable String title,
        @Nullable String address) {
}
