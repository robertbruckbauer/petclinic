package esy.rest;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class JsonJpaMapper {

    // tag::configure[]
    public static JsonMapper.Builder configure(final JsonMapper.Builder builder) {
        return builder
                .defaultMergeable(false) // <1>
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES); // <2>
    }
    // end::configure[]

    /**
     * Writes a JSON structure for a value object.
     *
     * @param value value object
     * @return JSON structure
     */
    public <T> String writeJson(final T value) {
        try {
            final var builder = JsonMapper.builder();
            final var mapper = configure(builder).build();
            return mapper.writeValueAsString(value);
        } catch (final JacksonException e) {
            throw new IllegalArgumentException(e.toString(), e);
        }
    }

    /**
     * Parses a JSON structure and creates a {@link JsonNode}.
     *
     * @param json JSON structure
     * @return {@link JsonNode}
     */
    public JsonNode parseJsonNode(final String json) {
        if (json.isBlank()) {
            throw new IllegalArgumentException("json structure is blank");
        }
        try {
            final var builder = JsonMapper.builder();
            final var mapper = configure(builder).build();
            return mapper.readTree(json);
        } catch (final JacksonException e) {
            throw new IllegalArgumentException(e.toString(), e);
        }
    }

    /**
     * Parses a JSON structure and creates a {@link Map}.
     *
     * @param json JSON structure
     * @return {@link Map}
     */
    public Map<String, Object> parseJsonMap(final String json) {
        if (json.isBlank()) {
            throw new IllegalArgumentException("json structure is blank");
        }
        try {
            final var builder = JsonMapper.builder();
            final var mapper = configure(builder).build();
            final var typeRef = new TypeReference<Map<String, Object>>() {};
            return mapper.readValue(json, typeRef);
        } catch (final JacksonException e) {
            throw new IllegalArgumentException(e.toString(), e);
        }
    }

    /**
     * Parses a JSON structure and creates a value object.
     *
     * @param json JSON structure
     * @param type value type
     * @param allPatcher {@link Consumer} for patches
     * @return value object
     */
    @SafeVarargs
    public final <T> T parseJson(final String json, final Class<T> type, final Consumer<T>... allPatcher) {
        try {
            final var builder = JsonMapper.builder();
            final var mapper = configure(builder).build();
            final var value = mapper.readValue(json, type);
            for (final var patcher : allPatcher) {
                patcher.accept(value);
            }
            return value;
        } catch (final JacksonException e) {
            throw new IllegalArgumentException(e.toString(), e);
        }
    }

    /**
     * Parses a JSON structure and creates a list of value objects.
     *
     * @param json JSON structure
     * @param type value type
     * @param allPatcher {@link Consumer} for patches
     * @return list of value objects
     */
    @SafeVarargs
    @SuppressWarnings("unchecked") // no other solution
    public final <T> List<T> parseJsonContent(final String json, final Class<T> type, final Consumer<T>... allPatcher) {
        try {
            final var builder = JsonMapper.builder();
            final var mapper = configure(builder).build();
            final var mappedType = mapper.getTypeFactory().constructParametricType(JsonJpaCollectionModel.class, type);
            final var allValue = ((JsonJpaCollectionModel<T>) mapper.readValue(json, mappedType)).getContent();
            for (final var value : allValue) {
                for (final var patcher : allPatcher) {
                    patcher.accept(value);
                }
            }
            return allValue;
        } catch (final JacksonException e) {
            throw new IllegalArgumentException(e.toString(), e);
        }
    }
}
