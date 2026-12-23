package esy.backend.location;

import esy.api.location.Location;
import esy.api.location.QLocation;
import esy.rest.JsonJpaQueryRepository;
import esy.rest.JsonJpaRestRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "location", collectionResourceRel = "allLocation")
public interface LocationRepository extends JsonJpaRestRepository<Location>, JsonJpaQueryRepository<Location, QLocation> {

    @Override
    default void customize(final QuerydslBindings bindings, final QLocation root) {
        bindings.bind(String.class).first(this::stringEqOrLikeIgnoreCaseBinding);
    }
}
