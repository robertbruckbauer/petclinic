package esy.backend.ping;

import esy.api.ping.Ping;
import esy.api.ping.QPing;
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
