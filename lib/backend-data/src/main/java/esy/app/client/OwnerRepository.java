package esy.app.client;

import esy.api.client.Owner;
import esy.api.client.QOwner;
import esy.rest.JsonJpaRestRepository;
import esy.rest.JsonJpaQueryRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "owner", collectionResourceRel = "allOwner")
public interface OwnerRepository extends JsonJpaRestRepository<Owner>, JsonJpaQueryRepository<Owner, QOwner> {

    @Override
    default void customize(final QuerydslBindings bindings, final QOwner root) {
        bindings.bind(String.class).first(this::stringContainsOrLikeIgnoreCaseBinding);
    }
}
