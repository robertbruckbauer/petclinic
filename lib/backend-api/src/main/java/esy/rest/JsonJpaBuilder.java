package esy.rest;

import com.querydsl.core.types.Path;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builds a JSON property map keyed by Querydsl path names, then materializes an entity via {@link JsonJpaMapper}.
 */
public final class JsonJpaBuilder<E> {

    private final Class<E> type;
    private final Map<String, Object> allField = new LinkedHashMap<>();

    private JsonJpaBuilder(final Class<E> type) {
        this.type = type;
    }

    public static <E> JsonJpaBuilder<E> of(final Class<E> type) {
        return new JsonJpaBuilder<>(type);
    }

    public JsonJpaBuilder<E> setValue(final Path<?> path, final @Nullable Object value) {
        this.allField.put(path.getMetadata().getName(), value);
        return this;
    }

    public JsonJpaBuilder<E> setPath(final Path<?> path, final Object... allSegment) {
        final var value = Arrays.stream(allSegment)
                .map(String::valueOf)
                .collect(Collectors.joining("/"));
        return setValue(path, value);
    }

    public JsonJpaBuilder<E> setArray(final Path<?> path, final Object... allElement) {
        return setValue(path, List.of(allElement));
    }

    public String writeJson() {
        return new JsonJpaMapper().writeJson(this.allField);
    }

    public E build() {
        return new JsonJpaMapper().parseJson(writeJson(), this.type);
    }
}
