package esy.backend.owner;

import esy.api.owner.Owner;
import esy.api.owner.QOwner;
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
public class OwnerRepositoryTest {

    @Autowired
    private OwnerRepository ownerRepository;

    static Owner createWithName(final String name) {
        return JsonJpaBuilder.of(Owner.class)
                .setValue(QOwner.owner.name, name)
                .setValue(QOwner.owner.address, "Bergweg 1, 5400 Hallein")
                .setValue(QOwner.owner.contact, "+43 660 5557683")
                .build();
    }

    @Test
    void findOwnerNoElement() {
        assertEquals(0, ownerRepository.count());
        assertTrue(ownerRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(ownerRepository.existsById(entityId));
        assertFalse(ownerRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql("/sql/owner.sql")
    void findOwner() {
        assertEquals(3, ownerRepository.count());
        final var allEntity = ownerRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(ownerRepository.existsById(entityId));
        assertTrue(ownerRepository.findById(entityId).isPresent());
        assertTrue(ownerRepository.findOne(QOwner.owner.name.eq("Toby Elsden")).isPresent());
        assertTrue(ownerRepository.findOne(QOwner.owner.name.eq("Emma Milner")).isPresent());
        assertTrue(ownerRepository.findOne(QOwner.owner.name.eq("Dave Milner")).isPresent());
    }

    static Stream<Owner> saveOwner() {
        return Stream.of(
                createWithName("Jörg Weiß"),
                JsonJpaBuilder.of(Owner.class)
                        .setValue(QOwner.owner.name, "Bärbel Krüger")
                        .setValue(QOwner.owner.title, "Dr.")
                        .setValue(QOwner.owner.address, "Domplatz 2, 5020 Salzburg")
                        .setValue(QOwner.owner.contact, "me@we.com")
                        .build());
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/owner.sql")
    void saveOwner(final Owner entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());

        final var entity1 = ownerRepository.saveAndFlush(entity0);
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
    }

    @Test
    @Sql("/sql/owner.sql")
    void saveOwnerUniqueConstraint() {
        final var entity = createWithName("Toby Elsden");
        assertThrows(DataIntegrityViolationException.class, () -> ownerRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void saveOwnerNotNullConstraint(final String name) {
        final var entity = createWithName(name);
        assertThrows(ConstraintViolationException.class, () -> ownerRepository.saveAndFlush(entity));
    }
}
