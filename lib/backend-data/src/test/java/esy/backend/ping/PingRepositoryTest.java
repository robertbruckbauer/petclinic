package esy.backend.ping;

import esy.api.ping.Ping;
import esy.api.ping.QPing;
import esy.rest.JsonJpaBuilder;
import esy.spring.RepositoryTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@RepositoryTest
public class PingRepositoryTest {

    @Autowired
    private PingRepository pingRepository;

    static Ping createWithTime(final LocalDateTime time) {
        return JsonJpaBuilder.of(Ping.class)
                .setValue(QPing.ping.at, Ping.TIME_FORMATTER.format(time))
                .build();
    }

    static Stream<LocalDateTime> savePing() {
        return Stream.of(
                LocalDateTime.now(),
                LocalDateTime.of(LocalDate.now(), LocalTime.of(1, 3, 5, 123456789)),
                LocalDateTime.of(LocalDate.of(2024, 4, 22), LocalTime.now()),
                LocalDateTime.of(2000, 1, 1, 0, 0, 0, 0),
                LocalDateTime.of(2000, 12, 31, 23, 59, 59, 999999999));
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/ping.sql")
    void savePing(final LocalDateTime at) {
        final var entity0 = createWithTime(at);
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());

        final var entity1 = pingRepository.saveAndFlush(entity0);
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
    }

    @Test
    @Sql("/sql/ping.sql")
    void findPing() {
        assertEquals(2, pingRepository.count());
        final var entityId = UUID.fromString("a2222222-2222-beef-dead-beefdeadbeef");
        assertTrue(pingRepository.existsById(entityId));
        final var entity = pingRepository.findById(entityId).orElseThrow();
        assertEquals(LocalDateTime.of(2024, 4, 23, 11, 16, 31), entity.getAt());
    }

    @Test
    void findPingNoElement() {
        assertEquals(0, pingRepository.count());
        assertTrue(pingRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(pingRepository.existsById(entityId));
        assertFalse(pingRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql("/sql/ping.sql")
    void findAll() {
        assertEquals(2, pingRepository.count());
        assertEquals(2, pingRepository.findAll().size());
        assertEquals(1, pingRepository.count(QPing.ping.at.before(LocalDateTime.of(2024, 4, 23, 0, 0))));
    }
}
