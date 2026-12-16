package esy.app.basis;

import esy.api.basis.Enum;
import esy.api.basis.QEnum;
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
public class EnumRepositoryTest {

    static final String ENUM_ART = "TEST";

    @Autowired
    private EnumRepository enumRepository;

    static Enum createWithName(final String art, final long code, final String name) {
        return JsonJpaBuilder.of(Enum.class)
                .setValue(QEnum.enum$.art, art)
                .setValue(QEnum.enum$.code, code)
                .setValue(QEnum.enum$.name, name)
                .setValue(QEnum.enum$.text, "A " + name)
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
    void saveEnum(final String name) {
        final var code = enumRepository.count(ENUM_ART);
        final var entity0 = createWithName(ENUM_ART, code, name);
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertEquals(ENUM_ART, entity0.getArt());
        assertEquals(code, entity0.getCode());
        assertEquals(name, entity0.getName());
        assertEquals("A " + name, entity0.getText());

        final var entity1 = enumRepository.saveAndFlush(entity0);
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
    }

    @Test
    @Sql("/sql/enum.sql")
    void saveEnumUniqueCodeConstraint() {
        final var entity = createWithName(ENUM_ART, 0L, "Zeta");
        assertThrows(DataIntegrityViolationException.class, () -> enumRepository.saveAndFlush(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void saveEnumUniqueNameConstraint() {
        final var entity = createWithName(ENUM_ART, 9L, "A");
        assertThrows(DataIntegrityViolationException.class, () -> enumRepository.saveAndFlush(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void saveEnumOtherArt() {
        final var entity = createWithName("OTHER", 1L, "B");
        assertTrue(enumRepository.saveAndFlush(entity).isPersisted());
        assertEquals(3, enumRepository.count(ENUM_ART));
        assertEquals(2, enumRepository.count("OTHER"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void saveEnumNotNullConstraint(final String name) {
        final var entity = createWithName(ENUM_ART, 0L, name);
        assertThrows(ConstraintViolationException.class, () -> enumRepository.saveAndFlush(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void findEnum() {
        final var entity = enumRepository.findByCode(ENUM_ART, 1L).orElseThrow();
        assertEquals("B", entity.getName());
        assertEquals("Beta", entity.getText());
        assertEquals(entity, enumRepository.findByName(ENUM_ART, "B").orElseThrow());
        assertTrue(enumRepository.existsById(entity.getId()));
        assertTrue(enumRepository.findById(entity.getId()).orElseThrow().isEqual(entity));
    }

    @Test
    @Sql("/sql/enum.sql")
    void findEnumNotFound() {
        assertTrue(enumRepository.findByCode(ENUM_ART, 26L).isEmpty());
        assertTrue(enumRepository.findByName(ENUM_ART, "Z").isEmpty());
        assertTrue(enumRepository.findByCode("NONE", 0L).isEmpty());
    }

    @Test
    void findEnumNoElement() {
        assertEquals(0, enumRepository.count());
        final var entityId = UUID.randomUUID();
        assertFalse(enumRepository.existsById(entityId));
        assertFalse(enumRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql("/sql/enum.sql")
    void findAll() {
        assertEquals(3, enumRepository.count(ENUM_ART));
        final var allEntity = enumRepository.findAll(ENUM_ART);
        assertEquals(3, allEntity.size());
        assertEquals("A", allEntity.get(0).getName());
        assertEquals("B", allEntity.get(1).getName());
        assertEquals("C", allEntity.get(2).getName());
    }
}
