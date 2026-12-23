package esy.backend.location;

import esy.api.location.Location;
import esy.api.location.QLocation;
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
public class LocationRepositoryTest {

    @Autowired
    private LocationRepository locationRepository;

    static Location createWithExternalId(final String externalId) {
        return JsonJpaBuilder.of(Location.class)
                .setValue(QLocation.location.externalId, externalId)
                .build();
    }

    @Test
    void findLocationNoElement() {
        assertEquals(0, locationRepository.count());
        assertTrue(locationRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(locationRepository.existsById(entityId));
        assertFalse(locationRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql("/sql/location.sql")
    void findLocation() {
        assertEquals(3, locationRepository.count());
        final var allEntity = locationRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(locationRepository.existsById(entityId));
        assertTrue(locationRepository.findById(entityId).isPresent());
        assertTrue(locationRepository.findOne(QLocation.location.externalId.eq("POS-A")).isPresent());
        assertTrue(locationRepository.findOne(QLocation.location.externalId.eq("POS-B")).isPresent());
        assertTrue(locationRepository.findOne(QLocation.location.externalId.eq("POS-C")).isPresent());
    }

    static Stream<Location> saveLocation() {
        return Stream.of(
                createWithExternalId("POS-X"),
                createWithExternalId("POS-Y"));
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/location.sql")
    void saveLocation(final Location entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());

        final var entity1 = locationRepository.saveAndFlush(entity0);
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
    }

    @Test
    @Sql("/sql/location.sql")
    void saveLocationUniqueConstraint() {
        final var entity = createWithExternalId("POS-A");
        assertThrows(DataIntegrityViolationException.class, () -> locationRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void saveLocationNotNullConstraint(final String externalId) {
        final var entity = createWithExternalId(externalId);
        assertThrows(ConstraintViolationException.class, () -> locationRepository.saveAndFlush(entity));
    }
}
