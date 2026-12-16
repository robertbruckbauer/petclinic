package esy.app.retail;

import java.math.BigDecimal;

public record CreateSaleProductInput(
        String externalId,
        int amount,
        BigDecimal price) {
}
