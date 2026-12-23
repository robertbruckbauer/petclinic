package esy.backend.sale;

import esy.api.sale.Sale;
import esy.dto.retail.CreateSaleInput;
import esy.dto.retail.CreateSalePayload;
import esy.graphql.JsonJpaGraphqlControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class SaleGraphqlController extends JsonJpaGraphqlControllerBase {

    private final SaleRepository saleRepository;
    private final SaleService saleService;

    @QueryMapping
    @Transactional(readOnly = true)
    public long countSale() {
        return saleRepository.count();
    }

    @QueryMapping
    @Transactional(readOnly = true)
    public Optional<Sale> saleById(@Argument("id") final UUID id) {
        return saleRepository.findById(id);
    }

    @MutationMapping
    @Transactional
    public CreateSalePayload createSale(@Argument("input") final CreateSaleInput input) {
        return saleService.createSale(input);
    }
}
