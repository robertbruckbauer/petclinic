package esy.app.retail;

import org.jspecify.annotations.Nullable;

import java.util.UUID;

public record CreateSalePointOfSaleInput(
        @Nullable UUID id,
        @Nullable String externalId) {
}
