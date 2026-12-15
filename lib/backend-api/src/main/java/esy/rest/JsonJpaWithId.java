package esy.rest;


import java.util.UUID;

public interface JsonJpaWithId<S> {

    /**
     * Creates a new instance with a new UUID.
     * Merges all properties into this instance.
     *
     * @param id new UUID
     * @return new instance
     */
    S withId(final UUID id);

    /**
     * Merges all properties from the given instance
     * into this instance and returns {@code this}.
     *
     * @param that source instance
     * @return this instance
     */
    S merge(final S that);
}
