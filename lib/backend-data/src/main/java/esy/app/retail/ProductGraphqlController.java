package esy.app.retail;

import esy.api.retail.Product;
import esy.api.retail.Sale;
import esy.graphql.JsonJpaGraphqlControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ProductGraphqlController extends JsonJpaGraphqlControllerBase {

    private final SaleRepository saleRepository;

    @BatchMapping
    @Transactional(readOnly = true)
    public Map<Product, Sale> sale(final List<Product> allProduct) {
        return mapManyToOne(allProduct, Product::getSale, saleRepository::findAllById);
    }
}
