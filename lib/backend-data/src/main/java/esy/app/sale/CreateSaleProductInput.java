package esy.app.sale;

import java.math.BigDecimal;

public record CreateSaleProductInput(
        String externalId,
        int amount,
        BigDecimal price) {
}
