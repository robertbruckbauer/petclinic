package esy.app.sale;

import org.jspecify.annotations.Nullable;

import java.util.UUID;

public record CreateSaleCustomerInput(
        @Nullable UUID id,
        @Nullable String name,
        @Nullable String title,
        @Nullable String address) {
}
