package esy.backend.pet;

import esy.backend.owner.OwnerRepository;
import esy.api.pet.Pet;
import esy.api.pet.QPet;
import esy.api.shared.Sex;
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

import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class PetRepositoryTest {

    static final UUID OWNER_ID = UUID.fromString("b1111111-1111-beef-dead-beefdeadbeef");
    static final UUID OWNER_WITH_PET_ID = UUID.fromString("b2222222-2222-beef-dead-beefdeadbeef");

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private PetRepository petRepository;

    static Pet createWithName(final String name) {
        return JsonJpaBuilder.of(Pet.class)
                .setValue(QPet.pet.name, name)
                .setValue(QPet.pet.born, "2021-04-22")
                .setValue(QPet.pet.species, "Cat")
                .setValue(QPet.pet.sex, Sex.M)
                .build();
    }

    @Test
    void findPetNoElement() {
        assertEquals(0, petRepository.count());
        assertTrue(petRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(petRepository.existsById(entityId));
        assertFalse(petRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void findPet() {
        assertEquals(3, petRepository.count());
        final var allEntity = petRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(petRepository.existsById(entityId));
        assertTrue(petRepository.findById(entityId).isPresent());
        assertTrue(petRepository.findOne(QPet.pet.name.eq("Odi")).isPresent());
        assertTrue(petRepository.findOne(QPet.pet.name.eq("Tom")).isPresent());
        assertTrue(petRepository.findOne(QPet.pet.name.eq("Garfield")).isPresent());
        assertEquals(3, petRepository.findAllByOwnerIdIn(Set.of(OWNER_WITH_PET_ID)).size());
        assertTrue(petRepository.findAllByOwnerIdIn(Set.of(OWNER_ID)).isEmpty());
    }

    static Stream<Pet> savePet() {
        return Stream.of(
                createWithName("Käthe"),
                JsonJpaBuilder.of(Pet.class)
                        .setValue(QPet.pet.name, "Jörg")
                        .setValue(QPet.pet.born, "2019-11-05")
                        .setValue(QPet.pet.species, "Dog")
                        .setValue(QPet.pet.sex, Sex.F)
                        .build());
    }

    @ParameterizedTest
    @MethodSource
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void savePet(final Pet entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());
        assertNull(entity0.getOwner());

        final var owner = ownerRepository.findById(OWNER_ID).orElseThrow();
        final var entity1 = petRepository.saveAndFlush(entity0.setOwner(owner));
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
        assertNotNull(entity1.getOwner());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void savePetWithSameNameDifferentOwner() {
        final var owner = ownerRepository.findById(OWNER_ID).orElseThrow();
        final var entity = petRepository.saveAndFlush(createWithName("Odi").setOwner(owner));
        assertTrue(entity.isPersisted());
        assertEquals(4, petRepository.count());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void savePetUniqueConstraint() {
        final var owner = ownerRepository.findById(OWNER_WITH_PET_ID).orElseThrow();
        final var entity = createWithName("Odi").setOwner(owner);
        assertThrows(DataIntegrityViolationException.class, () -> petRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @Sql("/sql/owner.sql")
    void savePetNotNullConstraint(final String name) {
        final var owner = ownerRepository.findById(OWNER_ID).orElseThrow();
        final var entity = createWithName(name).setOwner(owner);
        assertThrows(ConstraintViolationException.class, () -> petRepository.saveAndFlush(entity));
    }

    @Test
    void savePetNoOwnerConstraint() {
        final var entity = createWithName("Odi");
        assertThrows(DataIntegrityViolationException.class, () -> petRepository.saveAndFlush(entity));
    }
}
