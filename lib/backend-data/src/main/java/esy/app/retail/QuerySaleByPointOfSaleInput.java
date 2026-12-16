package esy.app.retail;

import org.jspecify.annotations.Nullable;

public record QuerySaleByPointOfSaleInput(
        @Nullable String pointOfSaleExternalId,
        @Nullable Integer invoiceStatus) {
}
