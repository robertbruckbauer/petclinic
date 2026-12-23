package esy.backend.owner;

import esy.api.owner.Owner;
import esy.api.owner.QOwner;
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
