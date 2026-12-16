package esy.app.clinic;

import esy.api.clinic.QVet;
import esy.api.clinic.Vet;
import esy.rest.JsonJpaBuilder;
import esy.spring.RepositoryTest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class VetRepositoryTest {

    @Autowired
    private VetRepository vetRepository;

    static Vet createWithName(final String name) {
        return JsonJpaBuilder.of(Vet.class)
                .setValue(QVet.vet.name, name)
                .build();
    }

    @Test
    void findVetNoElement() {
        assertEquals(0, vetRepository.count());
        assertTrue(vetRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(vetRepository.existsById(entityId));
        assertFalse(vetRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql("/sql/vet.sql")
    void findVet() {
        assertEquals(3, vetRepository.count());
        final var allEntity = vetRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(vetRepository.existsById(entityId));
        assertTrue(vetRepository.findById(entityId).isPresent());
        assertTrue(vetRepository.findOne(QVet.vet.name.eq("Alex Fleming")).isPresent());
        assertTrue(vetRepository.findOne(QVet.vet.name.eq("Phillip Dick")).isPresent());
        assertTrue(vetRepository.findOne(QVet.vet.name.eq("Mark Allen")).isPresent());
    }

    static Stream<Vet> saveVet() {
        return Stream.of(
                JsonJpaBuilder.of(Vet.class)
                        .setValue(QVet.vet.name, "Jörg Weiß")
                        .setArray(QVet.vet.allSkill, "Surgery")
                        .setArray(QVet.vet.allSpecies, "Rat")
                        .build(),
                JsonJpaBuilder.of(Vet.class)
                        .setValue(QVet.vet.name, "Bärbel Krüger")
                        .setArray(QVet.vet.allSkill, "Z", "A")
                        .setArray(QVet.vet.allSpecies, "Dog", "Cat")
                        .build());
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/vet.sql")
    void saveVet(final Vet entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());

        final var entity1 = vetRepository.saveAndFlush(entity0);
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(1L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
        assertEquals(entity0.getAllSkill(), entity1.getAllSkill());
        assertEquals(entity0.getAllSpecies(), entity1.getAllSpecies());
    }

    @Test
    @Sql("/sql/vet.sql")
    void saveVetUniqueConstraint() {
        final var entity = createWithName("Alex Fleming");
        assertThrows(DataIntegrityViolationException.class, () -> vetRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void saveVetNotNullConstraint(final String name) {
        final var entity = createWithName(name);
        assertThrows(ConstraintViolationException.class, () -> vetRepository.saveAndFlush(entity));
    }
}
