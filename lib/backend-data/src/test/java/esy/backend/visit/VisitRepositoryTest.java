package esy.backend.visit;

import esy.backend.vet.VetRepository;
import esy.api.visit.QVisit;
import esy.api.visit.Visit;
import esy.backend.pet.PetRepository;
import esy.rest.JsonJpaBuilder;
import esy.spring.RepositoryTest;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class VisitRepositoryTest {

    static final UUID PET_ID = UUID.fromString("c1111111-1111-beef-dead-beefdeadbeef");
    static final UUID VET_ID = UUID.fromString("d1111111-1111-beef-dead-beefdeadbeef");

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private VisitRepository visitRepository;

    static Visit createWithDate(final String date) {
        return JsonJpaBuilder.of(Visit.class)
                .setValue(QVisit.visit.date, date)
                .setValue(QVisit.visit.time, "13:27")
                .setValue(QVisit.visit.text, "Lorem ipsum")
                .build();
    }

    @Test
    void findVisitNoElement() {
        assertEquals(0, visitRepository.count());
        assertTrue(visitRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(visitRepository.existsById(entityId));
        assertFalse(visitRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void findVisit() {
        assertEquals(3, visitRepository.count());
        final var allEntity = visitRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(visitRepository.existsById(entityId));
        assertTrue(visitRepository.findById(entityId).isPresent());
        assertTrue(visitRepository.findOne(QVisit.visit.text.eq("Vaccination")).isPresent());
        assertTrue(visitRepository.findOne(QVisit.visit.text.eq("Check-up")).isPresent());
        assertTrue(visitRepository.findOne(QVisit.visit.text.eq("Walk-in")).isPresent());
        assertEquals(1, visitRepository.count(QVisit.visit.pet.name.eq("Odi")));
        assertEquals(1, visitRepository.count(QVisit.visit.vet.name.eq("Phillip Dick")));
        assertEquals(0, visitRepository.count(QVisit.visit.vet.name.eq("Mark Allen")));
    }

    static Stream<Visit> saveVisit() {
        return Stream.of(
                createWithDate("2021-04-23"),
                JsonJpaBuilder.of(Visit.class)
                        .setValue(QVisit.visit.date, "2021-04-24")
                        .setValue(QVisit.visit.text, "Tschüss und schöne Grüße!")
                        .setValue(QVisit.visit.billable, true)
                        .setValue(QVisit.visit.duration, "PT45M")
                        .build());
    }

    @ParameterizedTest
    @MethodSource
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void saveVisit(final Visit entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());
        assertNull(entity0.getPet());
        assertNull(entity0.getVet());

        final var pet = petRepository.findById(PET_ID).orElseThrow();
        final var vet = vetRepository.findById(VET_ID).orElseThrow();
        final var entity1 = visitRepository.saveAndFlush(entity0.setPet(pet).setVet(vet));
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
        assertNotNull(entity1.getPet());
        assertNotNull(entity1.getVet());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void saveVisitWithPetOnly() {
        final var pet = petRepository.findById(PET_ID).orElseThrow();
        final var entity = visitRepository.saveAndFlush(createWithDate("2021-04-23").setPet(pet));
        assertTrue(entity.isPersisted());
        assertNotNull(entity.getPet());
        assertNull(entity.getVet());
    }

    @Test
    @Sql("/sql/vet.sql")
    void saveVisitWithVetOnly() {
        final var vet = vetRepository.findById(VET_ID).orElseThrow();
        final var entity = visitRepository.saveAndFlush(createWithDate("2021-04-23").setVet(vet));
        assertTrue(entity.isPersisted());
        assertNull(entity.getPet());
        assertNotNull(entity.getVet());
    }

    @Test
    void saveVisitOnly() {
        final var entity = visitRepository.saveAndFlush(createWithDate("2021-04-23"));
        assertTrue(entity.isPersisted());
        assertNull(entity.getPet());
        assertNull(entity.getVet());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void saveVisitUniqueConstraint() {
        final var pet = petRepository.findById(PET_ID).orElseThrow();
        final var entity = createWithDate("2021-04-20").setPet(pet);
        assertThrows(DataIntegrityViolationException.class, () -> visitRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullSource
    void saveVisitNotNullConstraint(final String date) {
        final var entity = createWithDate(date);
        assertThrows(ConstraintViolationException.class, () -> visitRepository.saveAndFlush(entity));
    }
}
