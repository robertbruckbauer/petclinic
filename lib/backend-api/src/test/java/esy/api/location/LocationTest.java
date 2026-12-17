package esy.api.location;

import esy.rest.JsonJpaBuilder;
import esy.rest.JsonJpaMapper;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("fast")
class LocationTest {

    static Location createWithExternalId(@Nullable final String externalId) {
        return JsonJpaBuilder.of(Location.class)
                .setValue(QLocation.location.externalId, externalId)
                .build();
    }

    @Test
    void equalsHashcodeToString() {
        final var externalId = "POS-A";
        final var entity = createWithExternalId(externalId);
        // Identisches Objekt
        assertTrue(entity.equals(entity));
        assertTrue(entity.isEqual(entity));
        assertEquals(entity.hashCode(), entity.hashCode());
        assertEquals(entity.toString(), entity.toString());
        // Gleiches Objekt
        final var clone = createWithExternalId(externalId);
        assertNotSame(entity, clone);
        assertFalse(entity.equals(clone));
        assertTrue(entity.isEqual(clone));
        assertNotEquals(clone.hashCode(), entity.hashCode());
        assertNotEquals(clone.toString(), entity.toString());
        // Anderes Objekt
        final var other = createWithExternalId(externalId.toLowerCase());
        assertNotSame(entity, other);
        assertFalse(entity.equals(other));
        assertFalse(entity.isEqual(other));
        assertNotEquals(other.hashCode(), entity.hashCode());
        assertNotEquals(other.toString(), entity.toString());
        // Kein Objekt
        assertFalse(entity.equals(null));
        assertFalse(entity.isEqual(null));
        // Falsches Objekt
        assertFalse(entity.equals(this));
    }

    @Test
    void writeJson() {
        final var entity = createWithExternalId("POS-A");
        final var json = new JsonJpaMapper().parseJsonNode(entity.writeJson());
        assertFalse(json.at("/version").isMissingNode());
        assertFalse(json.at("/id").isMissingNode());
        assertFalse(json.at("/externalId").isMissingNode());
    }

    @Test
    void withId() {
        final var entity0 = createWithExternalId("POS-A");
        assertNotNull(entity0.getId());
        assertNotNull(entity0.getExternalId());
        final var entity1 = entity0.withId(entity0.getId());
        assertSame(entity0, entity1);
        assertTrue(entity0.isEqual(entity1));
        final var entity2 = entity0.withId(UUID.randomUUID());
        assertNotSame(entity0, entity2);
        assertTrue(entity0.isEqual(entity2));
    }

    @Test
    void jsonExternalId() {
        final var externalId = "POS-A";
        final var entity = createWithExternalId(externalId);
        assertDoesNotThrow(entity::verify);
        assertEquals(externalId, entity.getExternalId());
    }

    static Stream<Location> jsonExternalIdConstraints() {
        return Stream.of(
                createWithExternalId(null),
                createWithExternalId(""),
                createWithExternalId(" "),
                createWithExternalId("\t"),
                createWithExternalId("\n"));
    }

    @ParameterizedTest
    @MethodSource
    void jsonExternalIdConstraints(final Location entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }
}
