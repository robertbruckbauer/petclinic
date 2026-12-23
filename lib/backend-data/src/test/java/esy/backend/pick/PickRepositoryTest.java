package esy.backend.pick;

import esy.api.pick.Pick;
import esy.api.pick.QPick;
import esy.rest.JsonJpaBuilder;
import esy.spring.RepositoryTest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class PickRepositoryTest {

    static final String PICK_ART = "TEST";

    @Autowired
    private PickRepository pickRepository;

    static Pick createWithName(final String art, final long code, final String name) {
        return JsonJpaBuilder.of(Pick.class)
                .setValue(QPick.pick.art, art)
                .setValue(QPick.pick.code, code)
                .setValue(QPick.pick.name, name)
                .setValue(QPick.pick.text, "A " + name)
                .build();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Äpfel",
            "Öl",
            "Übel",
            "Spaß"
    })
    @Sql("/sql/enum.sql")
    void savePick(final String name) {
        final var code = pickRepository.count(PICK_ART);
        final var entity0 = createWithName(PICK_ART, code, name);
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertEquals(PICK_ART, entity0.getArt());
        assertEquals(code, entity0.getCode());
        assertEquals(name, entity0.getName());
        assertEquals("A " + name, entity0.getText());

        final var entity1 = pickRepository.saveAndFlush(entity0);
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
    }

    @Test
    @Sql("/sql/enum.sql")
    void savePickUniqueCodeConstraint() {
        final var entity = createWithName(PICK_ART, 0L, "Zeta");
        assertThrows(DataIntegrityViolationException.class, () -> pickRepository.saveAndFlush(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void savePickUniqueNameConstraint() {
        final var entity = createWithName(PICK_ART, 9L, "A");
        assertThrows(DataIntegrityViolationException.class, () -> pickRepository.saveAndFlush(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void savePickOtherArt() {
        final var entity = createWithName("OTHER", 1L, "B");
        assertTrue(pickRepository.saveAndFlush(entity).isPersisted());
        assertEquals(3, pickRepository.count(PICK_ART));
        assertEquals(2, pickRepository.count("OTHER"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void savePickNotNullConstraint(final String name) {
        final var entity = createWithName(PICK_ART, 0L, name);
        assertThrows(ConstraintViolationException.class, () -> pickRepository.saveAndFlush(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void findPick() {
        final var entity = pickRepository.findByCode(PICK_ART, 1L).orElseThrow();
        assertEquals("B", entity.getName());
        assertEquals("Beta", entity.getText());
        assertEquals(entity, pickRepository.findByName(PICK_ART, "B").orElseThrow());
        assertTrue(pickRepository.existsById(entity.getId()));
        assertTrue(pickRepository.findById(entity.getId()).orElseThrow().isEqual(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void findPickNotFound() {
        assertTrue(pickRepository.findByCode(PICK_ART, 26L).isEmpty());
        assertTrue(pickRepository.findByName(PICK_ART, "Z").isEmpty());
        assertTrue(pickRepository.findByCode("NONE", 0L).isEmpty());
    }

    @Test
    void findPickNoElement() {
        assertEquals(0, pickRepository.count());
        final var entityId = UUID.randomUUID();
        assertFalse(pickRepository.existsById(entityId));
        assertFalse(pickRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql("/sql/enum.sql")
    void findAll() {
        assertEquals(3, pickRepository.count(PICK_ART));
        final var allEntity = pickRepository.findAll(PICK_ART);
        assertEquals(3, allEntity.size());
        assertEquals("A", allEntity.get(0).getName());
        assertEquals("B", allEntity.get(1).getName());
        assertEquals("C", allEntity.get(2).getName());
    }
}
