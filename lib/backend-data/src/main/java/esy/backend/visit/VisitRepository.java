package esy.backend.visit;

import esy.api.visit.QVisit;
import esy.api.visit.Visit;
import esy.rest.JsonJpaRestRepository;
import esy.rest.JsonJpaQueryRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "visit", collectionResourceRel = "allVisit")
public interface VisitRepository extends JsonJpaRestRepository<Visit>, JsonJpaQueryRepository<Visit, QVisit> {

    @Override
    default void customize(final QuerydslBindings bindings, final QVisit root) {
        bindings.bind(String.class).first(this::stringContainsOrLikeIgnoreCaseBinding);
        bindings.bind(root.date).all(this::localDateEqBetweenInBinding);
    }
}
