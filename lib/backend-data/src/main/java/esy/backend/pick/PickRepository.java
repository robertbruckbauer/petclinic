package esy.backend.pick;

import esy.api.pick.Pick;
import esy.api.pick.QPick;
import esy.rest.JsonJpaRestRepository;
import esy.rest.JsonJpaQueryRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.binding.QuerydslBindings;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource(exported = false)
public interface PickRepository extends JsonJpaRestRepository<Pick>, JsonJpaQueryRepository<Pick, QPick> {

    @Override
    default void customize(final QuerydslBindings bindings, final QPick root) {
        bindings.bind(root.code).all(this::longEqBetweenInBinding);
        bindings.bind(String.class).first(this::stringContainsOrLikeIgnoreCaseBinding);
    }

    /**
     * Returns all persisted values of given discriminator.
     *
     * @param art discriminator
     * @return persisted values
     */
    @Query("SELECT e FROM Pick e " +
            "WHERE e.art = ?1 " +
            "ORDER BY e.art ASC, e.code")
    List<Pick> findAll(String art);

    /**
     * Returns all persisted values of given discriminator
     * for a given unique code.
     * Orders by {@code name} column.
     *
     * @param art discriminator
     * @param code unique code
     * @return persisted values
     */
    @Query("SELECT e FROM Pick e " +
            "WHERE e.art = ?1 " +
            "AND e.code = ?2 " +
            "ORDER BY e.art ASC, e.code")
    Optional<Pick> findByCode(String art, Long code);

    /**
     * Returns all persisted values of given discriminator
     * for a given unique name.
     * Orders by {@code name} column.
     *
     * @param art discriminator
     * @param name unique name
     * @return persisted values
     */
    @Query("SELECT e FROM Pick e " +
            "WHERE e.art = ?1 " +
            "AND e.name = ?2 " +
            "ORDER BY e.art ASC, e.code")
    Optional<Pick> findByName(String art, String name);

    /**
     * Returns the number of persisted values of given discriminator.
     *
     * @param art discriminator
     * @return the number of values
     */
    @Query("SELECT COUNT(e) FROM Pick e " +
            "WHERE e.art = ?1")
    long count(String art);
}
