package esy.app.retail;

import java.util.List;

public record CreateSaleInput(
        String externalId,
        CreateSaleCustomerInput customer,
        CreateSalePointOfSaleInput pointOfSale,
        List<CreateSaleProductInput> allProduct) {
}
