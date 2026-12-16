package esy.app.basis;

import esy.api.basis.Ping;
import esy.api.basis.QPing;
import esy.rest.JsonJpaRestRepository;
import esy.rest.JsonJpaQueryRepository;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(exported = false)
public interface PingRepository extends JsonJpaRestRepository<Ping>, JsonJpaQueryRepository<Ping, QPing> {

    @Override
    default void customize(final QuerydslBindings bindings, final QPing root) {
        bindings.bind(root.at).all(this::localDateTimeEqBetweenInBinding);
    }
}
