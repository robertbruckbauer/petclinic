package esy.rest;

import esy.api.client.Owner;
import esy.api.client.QOwner;
import esy.api.shared.Address;
import esy.api.shared.Option;
import esy.api.shared.QOption;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("fast")
class JsonJpaBuilderTest {

    @Test
    void writeJsonEmpty() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .writeJson();
        assertEquals("{}", json);
    }

    @Test
    void writeJsonPreservesInsertionOrder() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setValue(QOwner.owner.name, "Max Mustermann")
                .setValue(QOwner.owner.address, "Holzweg 1, 5400 Hallein, AT")
                .setValue(QOwner.owner.contact, "+43 670 1234567")
                .writeJson();
        assertEquals("""
                {"name":"Max Mustermann","address":"Holzweg 1, 5400 Hallein, AT","contact":"+43 670 1234567"}""",
                json);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "R2D2",
            "a\"b\\c\nd\te"
    })
    void setValueString(final String name) {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setValue(QOwner.owner.name, name)
                .writeJson();
        assertEquals("""
                {"name":"%s"}"""
                .formatted(escapeJsonString(name)),
                json);
    }

    @Test
    void setValueNull() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setValue(QOwner.owner.address, null)
                .writeJson();
        assertEquals("""
                {"address":null}""",
                json);
    }

    @Test
    void setValueObject() {
        final var address = Address.of("Hauptstrasse 1|5020|Salzburg|AT", '|');
        final var json = JsonJpaBuilder.of(Owner.class)
                .setValue(QOwner.owner.address, address)
                .writeJson();
        assertEquals("""
                {"address":{"city":"Salzburg","country":"AT","street":"Hauptstrasse 1","zip":"5020"}}""",
                json);
    }

    @Test
    void setValueOverwritesSamePath() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setValue(QOwner.owner.name, "Max Mustermann")
                .setValue(QOwner.owner.name, "Mia Musterfrau")
                .writeJson();
        assertEquals("""
                {"name":"Mia Musterfrau"}""",
                json);
    }

    @Test
    void setPathJoinsSegments() {
        final var id = UUID.fromString("22b57b9d-a001-1e47-555c-486f8862d91f");
        final var json = JsonJpaBuilder.of(Owner.class)
                .setPath(QOwner.owner.address, "/api/address", id)
                .writeJson();
        assertEquals("""
                {"address":"/api/address/22b57b9d-a001-1e47-555c-486f8862d91f"}""",
                json);
    }

    @Test
    void setPathSingleSegment() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setPath(QOwner.owner.address, "/api/address")
                .writeJson();
        assertEquals("""
                {"address":"/api/address"}""",
                json);
    }

    @Test
    void setPathNoSegments() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setPath(QOwner.owner.address)
                .writeJson();
        assertEquals("""
                {"address":""}""",
                json);
    }

    @Test
    void setArrayOfStrings() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setArray(QOwner.owner.allPet, "+43", "670", "1234567")
                .writeJson();
        assertEquals("""
                {"allPet":["+43","670","1234567"]}""",
                json);
    }

    @Test
    void setArrayEmpty() {
        final var json = JsonJpaBuilder.of(Owner.class)
                .setArray(QOwner.owner.allPet)
                .writeJson();
        assertEquals("""
                {"allPet":[]}""",
                json);
    }

    @Test
    void setArrayOfObjects() {
        final var color = JsonJpaBuilder.of(Option.class)
                .setValue(QOption.option.key, "color")
                .setValue(QOption.option.value, "red")
                .build();
        final var size = JsonJpaBuilder.of(Option.class)
                .setValue(QOption.option.key, "size")
                .setValue(QOption.option.value, "L")
                .build();
        final var json = JsonJpaBuilder.of(Owner.class)
                .setArray(QOwner.owner.allPet, color, size)
                .writeJson();
        assertEquals("""
                {"allPet":[{"key":"color","value":"red"},{"key":"size","value":"L"}]}""",
                json);
    }

    private static String escapeJsonString(final String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
