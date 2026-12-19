package esy.rest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository contract for {@link JsonJpaEntity} aggregates.
 * <p>
 * Extends Spring Data {@link Repository} and declares only the operations Spring Data REST need.
 * The type parameter is intentionally unbound; a {@link JsonJpaEntity} bound would erase
 * to that type and Spring Data REST would not detect {@code save} or {@code delete}.
 * <p>
 * Omits {@code deleteById} so the proxied {@code delete} publishes {@code @DomainEvents}.
 *
 * @param <T> aggregate root type; must be a {@link JsonJpaEntity}
 */
@NoRepositoryBean
public interface JsonJpaRestRepository<T> extends Repository<T, UUID> {

    /**
     * Persists a new or existing aggregate.
     * Spring Data REST uses this for {@code POST}, {@code PUT}, and {@code PATCH} on item and collection resources.
     */
    <S extends T> S save(S entity);

    /**
     * Loads one aggregate by id.
     * Spring Data REST uses this for {@code GET /{repository}/{id}} and before {@code DELETE}/{@code PUT}/{@code PATCH}.
     */
    Optional<T> findById(UUID id);

    /**
     * Whether an aggregate with the given id exists.
     * Not used by Spring Data REST; used by application and test code.
     */
    boolean existsById(UUID id);

    /**
     * Loads all aggregates.
     * Spring Data REST uses this for unpaged {@code GET /{repository}} when no pageable is applied.
     */
    List<T> findAll();

    /**
     * Loads aggregates by id.
     * Not used by Spring Data REST; used for GraphQL batch loaders.
     */
    List<T> findAllById(Iterable<UUID> ids);

    /**
     * Loads all aggregates with the given sort.
     * Spring Data REST uses this for {@code GET /{repository}?sort=…} without pagination.
     */
    List<T> findAll(Sort sort);

    /**
     * Loads a page of aggregates.
     * Spring Data REST uses this for paged {@code GET /{repository}?page=…&size=…}.
     */
    Page<T> findAll(Pageable pageable);

    /**
     * Returns the number of aggregates.
     * Not used by Spring Data REST item/collection CRUD; used by application and test code.
     */
    long count();

    /**
     * Deletes the given aggregate.
     * Spring Data REST uses this for {@code DELETE /{repository}/{id}} after {@link #findById}
     */
    void delete(T entity);

    /**
     * Flushes pending persistence-context changes to the database.
     * Not used by Spring Data REST; used by application and test code.
     */
    void flush();

    /**
     * Saves then flushes in one call.
     * Not used by Spring Data REST; used by application and test code.
     */
    <S extends T> S saveAndFlush(S entity);
}
