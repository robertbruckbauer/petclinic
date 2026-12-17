package esy.api.contact;

import esy.api.shared.Address;
import esy.api.shared.QAddress;
import esy.rest.JsonJpaBuilder;
import esy.rest.JsonJpaMapper;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("fast")
class ContactTest {

    static Contact createWithName(@Nullable final String name) {
        return JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, name)
                .build();
    }

    @Test
    void equalsHashcodeToString() {
        final var name = "Max Mustermann";
        final var entity = createWithName(name);
        // Identisches Objekt
        assertTrue(entity.equals(entity));
        assertTrue(entity.isEqual(entity));
        assertEquals(entity.hashCode(), entity.hashCode());
        assertEquals(entity.toString(), entity.toString());
        // Gleiches Objekt
        final var clone = createWithName(name);
        assertNotSame(entity, clone);
        assertFalse(entity.equals(clone));
        assertTrue(entity.isEqual(clone));
        assertNotEquals(clone.hashCode(), entity.hashCode());
        assertNotEquals(clone.toString(), entity.toString());
        // Anderes Objekt
        final var other = createWithName(name.toLowerCase());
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
        final var address = Address.of("Hauptstrasse 1|5020|Salzburg|AT", '|');
        final var entity = createWithName("Max Mustermann").setTitle("Dr.").setAddress(address);
        final var json = new JsonJpaMapper().parseJsonNode(entity.writeJson());
        assertFalse(json.at("/version").isMissingNode());
        assertFalse(json.at("/id").isMissingNode());
        assertFalse(json.at("/name").isMissingNode());
        assertFalse(json.at("/title").isMissingNode());
        assertFalse(json.at("/address").isMissingNode());
        assertFalse(json.at("/address/street").isMissingNode());
    }

    @Test
    void withId() {
        final var address = Address.of("Hauptstrasse 1|5020|Salzburg|AT", '|');
        final var entity0 = createWithName("Mia Musterfrau").setTitle("Dr.").setAddress(address);
        assertNotNull(entity0.getId());
        assertNotNull(entity0.getName());
        final var entity1 = entity0.withId(entity0.getId());
        assertSame(entity0, entity1);
        assertTrue(entity0.isEqual(entity1));
        final var entity2 = entity0.withId(UUID.randomUUID());
        assertNotSame(entity0, entity2);
        assertTrue(entity0.isEqual(entity2));
    }

    @Test
    void jsonName() {
        final var name = "Mia Musterfrau";
        final var entity = createWithName(name);
        assertDoesNotThrow(entity::verify);
        assertEquals(name, entity.getName());
    }

    static Stream<Contact> jsonNameConstraints() {
        return Stream.of(
                createWithName(null),
                createWithName(""),
                createWithName(" "),
                createWithName("\t"),
                createWithName("\n"));
    }

    @ParameterizedTest
    @MethodSource
    void jsonNameConstraints(final Contact entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Dr."})
    @NullSource
    void jsonTitle(final String title) {
        final var entity = createWithName("Mia Musterfrau").setTitle(title);
        assertDoesNotThrow(entity::verify);
        assertEquals(title, entity.getTitle());
    }

    @Test
    void jsonTitleOptional() {
        final var entity = createWithName("Mia Musterfrau");
        assertDoesNotThrow(entity::verify);
        assertNull(entity.getTitle());
    }

    static Stream<Contact> jsonTitleConstraints() {
        return Stream.of(
                createWithName("Max Mustermann").setTitle(""),
                createWithName("Max Mustermann").setTitle(" "),
                createWithName("Max Mustermann").setTitle("\t"),
                createWithName("Max Mustermann").setTitle("\n"));
    }

    @ParameterizedTest
    @MethodSource
    void jsonTitleConstraints(final Contact entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @Test
    void jsonAddress() {
        final var address = Address.of("Hauptstrasse 1|5020|Salzburg|AT", '|');
        final var entity = createWithName("Mia Musterfrau").setAddress(address);
        assertDoesNotThrow(entity::verify);
        assertEquals(address, entity.getAddress());
    }

    @Test
    void jsonAddressOptional() {
        final var entity = createWithName("Mia Musterfrau");
        assertDoesNotThrow(entity::verify);
        assertNull(entity.getAddress());
    }

    static Stream<Contact> jsonAddressConstraints() {
        return Stream.of(
                createWithName("Max Mustermann").setAddress(JsonJpaBuilder.of(Address.class)
                        .setValue(QAddress.address.street, "")
                        .setValue(QAddress.address.zip, "5020")
                        .setValue(QAddress.address.city, "Salzburg")
                        .setValue(QAddress.address.country, "AT")
                        .build()),
                createWithName("Max Mustermann").setAddress(JsonJpaBuilder.of(Address.class)
                        .setValue(QAddress.address.street, "Hauptstrasse 1")
                        .setValue(QAddress.address.zip, "")
                        .setValue(QAddress.address.city, "Salzburg")
                        .setValue(QAddress.address.country, "AT")
                        .build()),
                createWithName("Max Mustermann").setAddress(JsonJpaBuilder.of(Address.class)
                        .setValue(QAddress.address.street, "Hauptstrasse 1")
                        .setValue(QAddress.address.zip, "5020")
                        .setValue(QAddress.address.city, "")
                        .setValue(QAddress.address.country, "AT")
                        .build()),
                createWithName("Max Mustermann").setAddress(JsonJpaBuilder.of(Address.class)
                        .setValue(QAddress.address.street, "Hauptstrasse 1")
                        .setValue(QAddress.address.zip, "5020")
                        .setValue(QAddress.address.city, "Salzburg")
                        .setValue(QAddress.address.country, "")
                        .build()));
    }

    @ParameterizedTest
    @MethodSource
    void jsonAddressConstraints(final Contact entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }
}
