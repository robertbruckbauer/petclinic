package esy.app.clinic;

import esy.api.clinic.QVet;
import esy.api.clinic.Vet;
import esy.rest.JsonJpaRestRepository;
import esy.rest.JsonJpaQueryRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "vet", collectionResourceRel = "allVet")
public interface VetRepository extends JsonJpaRestRepository<Vet>, JsonJpaQueryRepository<Vet, QVet> {

    @Override
    default void customize(final QuerydslBindings bindings, final QVet root) {
        bindings.bind(String.class).first(this::stringContainsOrLikeIgnoreCaseBinding);
    }
}
