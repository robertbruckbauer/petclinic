package esy.graphql;

import esy.rest.JsonJpaEntity;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Base for GraphQL controllers with shared {@code @BatchMapping} helpers.
 */
public class JsonJpaGraphqlControllerBase {

    /**
     * Batch-loads a many-to-one (or owning-side one-to-one) association held on the source.
     * Collects non-null association ids from {@code allSource}, loads targets in one
     * {@code findAllById} call, and maps each source to its loaded target.
     * Sources with a null association are omitted from the result (GraphQL field resolves to null).
     *
     * @param allSource    batched GraphQL parent/source entities
     * @param association  getter for the related entity stub on the source (may be null)
     * @param findAllById  bulk load of targets by id
     * @return map of source to loaded target; only sources with a non-null association
     */
    protected final <S, T extends JsonJpaEntity<?>> Map<S, T> mapManyToOne(
            final List<S> allSource,
            final Function<S, @Nullable T> association,
            final Function<Collection<UUID>, List<T>> findAllById) {
        final var allId = allSource.stream()
                .map(association)
                .filter(Objects::nonNull)
                .map(JsonJpaEntity::getId)
                .collect(Collectors.toSet());
        final var allTargetById = findAllById.apply(allId).stream()
                .collect(Collectors.toMap(JsonJpaEntity::getId, Function.identity()));
        final var allTargetBySource = new LinkedHashMap<S, T>();
        for (final var source : allSource) {
            final var ref = association.apply(source);
            if (ref != null) {
                allTargetBySource.put(source, allTargetById.get(ref.getId()));
            }
        }
        return allTargetBySource;
    }

    /**
     * Batch-loads an optional one-to-one child keyed by parent id (inverse / child-owned FK).
     * Loads all matching children for the parent ids in one call, indexes them by the id of
     * {@code parentOfChild}, and maps each batched parent to its child when present.
     * Parents without a child are omitted from the result (GraphQL field resolves to null).
     * Map keys are always instances from {@code allParent}, not stubs from {@code parentOfChild}.
     *
     * @param allParent          batched GraphQL parent entities
     * @param findAllByParentId  bulk load of children for the given parent ids
     * @param parentOfChild      association from child to parent (may be null; id used for matching)
     * @return map of parent to child; only parents that have a child
     */
    protected final <P extends JsonJpaEntity<?>, C> Map<P, C> mapOneToOne(
            final List<P> allParent,
            final Function<Collection<UUID>, List<C>> findAllByParentId,
            final Function<C, @Nullable P> parentOfChild) {
        final var allParentId = allParent.stream()
                .map(JsonJpaEntity::getId)
                .collect(Collectors.toSet());
        final var allChildByParentId = new LinkedHashMap<UUID, C>();
        for (final var child : findAllByParentId.apply(allParentId)) {
            final var parent = parentOfChild.apply(child);
            if (parent != null) {
                allChildByParentId.put(parent.getId(), child);
            }
        }
        final var allChildByParent = new LinkedHashMap<P, C>();
        for (final var parent : allParent) {
            final var child = allChildByParentId.get(parent.getId());
            if (child != null) {
                allChildByParent.put(parent, child);
            }
        }
        return allChildByParent;
    }

    /**
     * Batch-loads a one-to-many collection keyed by parent id.
     * Loads all matching children for the parent ids in one call (caller supplies ordering),
     * groups them by the id of {@code parentOfChild}, and maps every batched parent to its list.
     * Parents with no children receive an empty list (never omitted).
     * Map keys are always instances from {@code allParent}, not stubs from {@code parentOfChild}.
     *
     * @param allParent          batched GraphQL parent entities
     * @param findAllByParentId  bulk load of children for the given parent ids
     * @param parentOfChild      association from child to parent (may be null; id used for matching)
     * @return map of every parent to its children (empty list when none)
     */
    protected final <P extends JsonJpaEntity<?>, C> Map<P, List<C>> mapOneToMany(
            final List<P> allParent,
            final Function<Collection<UUID>, List<C>> findAllByParentId,
            final Function<C, @Nullable P> parentOfChild) {
        final var allParentId = allParent.stream()
                .map(JsonJpaEntity::getId)
                .collect(Collectors.toSet());
        final var allChild = findAllByParentId.apply(allParentId);
        final var allChildByParentId = new LinkedHashMap<UUID, List<C>>();
        for (final var child : allChild) {
            final var parent = parentOfChild.apply(child);
            if (parent != null) {
                allChildByParentId
                        .computeIfAbsent(parent.getId(), ignored -> new ArrayList<>())
                        .add(child);
            }
        }
        final var allChildByParent = new LinkedHashMap<P, List<C>>();
        for (final var parent : allParent) {
            allChildByParent.put(parent, allChildByParentId.getOrDefault(parent.getId(), List.of()));
        }
        return allChildByParent;
    }
}
