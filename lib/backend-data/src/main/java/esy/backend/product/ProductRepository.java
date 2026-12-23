package esy.backend.product;

import esy.api.product.Product;
import esy.api.product.QProduct;
import esy.rest.JsonJpaQueryRepository;
import esy.rest.JsonJpaRestRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

@RepositoryRestResource(path = "product", collectionResourceRel = "allProduct")
public interface ProductRepository extends JsonJpaRestRepository<Product>, JsonJpaQueryRepository<Product, QProduct> {

    @Override
    default void customize(final QuerydslBindings bindings, final QProduct root) {
        bindings.bind(String.class).first(this::stringEqOrLikeIgnoreCaseBinding);
    }

    default List<Product> findAllBySaleIdInOrdered(final Collection<UUID> allSaleId) {
        if (allSaleId.isEmpty()) {
            return List.of();
        }
        final var allProduct = findAll(
                QProduct.product.sale.id.in(allSaleId),
                QProduct.product.sale.id.asc(),
                QProduct.product.rank.asc());
        return StreamSupport.stream(allProduct.spliterator(), false).toList();
    }
}
