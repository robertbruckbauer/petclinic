package esy.app.retail;

import esy.api.retail.QSale;
import esy.api.retail.Sale;
import esy.rest.JsonJpaQueryRepository;
import esy.rest.JsonJpaRestRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "sale", collectionResourceRel = "allSale")
public interface SaleRepository extends JsonJpaRestRepository<Sale>, JsonJpaQueryRepository<Sale, QSale> {

    @Override
    default void customize(final QuerydslBindings bindings, final QSale root) {
        bindings.bind(String.class).first(this::stringEqOrLikeIgnoreCaseBinding);
    }
}
