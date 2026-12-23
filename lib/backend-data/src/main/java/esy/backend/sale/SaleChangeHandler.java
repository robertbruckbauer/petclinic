package esy.backend.sale;

import esy.api.sale.SaleTotalPriceEvent;
import esy.backend.product.ProductRepository;
import esy.rest.JsonJpaChangeHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SaleChangeHandler implements JsonJpaChangeHandler {

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;

    @EventListener
    public void onSaleTotalPriceEvent(final SaleTotalPriceEvent event) {
        applyPriceTotal(event.saleId());
    }

    private void applyPriceTotal(final UUID saleId) {
        final var allProduct = productRepository.findAllBySaleIdInOrdered(List.of(saleId));
        var sum = BigDecimal.ZERO;
        for (final var product : allProduct) {
            sum = sum.add(BigDecimal.valueOf(product.getAmount()).multiply(product.getPrice().getValue()));
        }
        sum = sum.setScale(2, RoundingMode.HALF_UP);
        saleRepository.findById(saleId).orElseThrow().mergePriceTotal(sum);
    }
}
