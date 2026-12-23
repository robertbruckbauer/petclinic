package esy.backend.contact;

import esy.api.contact.Contact;
import esy.api.contact.QContact;
import esy.api.shared.Address;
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
public class ContactRepositoryTest {

    @Autowired
    private ContactRepository contactRepository;

    static Contact createWithName(final String name) {
        return JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, name)
                .build();
    }

    @Test
    void findContactNoElement() {
        assertEquals(0, contactRepository.count());
        assertTrue(contactRepository.findAll().isEmpty());
        final var entityId = UUID.randomUUID();
        assertFalse(contactRepository.existsById(entityId));
        assertFalse(contactRepository.findById(entityId).isPresent());
    }

    @Test
    @Sql("/sql/contact.sql")
    void findContact() {
        assertEquals(3, contactRepository.count());
        final var allEntity = contactRepository.findAll();
        final var entityId = allEntity.getFirst().getId();
        assertTrue(contactRepository.existsById(entityId));
        assertTrue(contactRepository.findById(entityId).isPresent());
        assertTrue(contactRepository.findOne(QContact.contact.name.eq("Max Mustermann")).isPresent());
        assertTrue(contactRepository.findOne(QContact.contact.name.eq("Mia Musterfrau")).isPresent());
        assertTrue(contactRepository.findOne(QContact.contact.name.eq("Tom Bombadil")).isPresent());
    }

    static Stream<Contact> saveContact() {
        final var address = Address.of("Hauptstrasse 1|5020|Salzburg|AT", '|');
        return Stream.of(
                createWithName("Jörg Weiß"),
                createWithName("Bärbel Krüger").setTitle("Dr.").setAddress(address));
    }

    @ParameterizedTest
    @MethodSource
    @Sql("/sql/contact.sql")
    void saveContact(final Contact entity0) {
        assertFalse(entity0.isPersisted());
        assertEquals(0L, entity0.getVersion());
        assertNotNull(entity0.getId());
        assertNotNull(entity0.getName());

        final var entity1 = contactRepository.saveAndFlush(entity0);
        assertNotNull(entity1);
        assertNotSame(entity0, entity1);
        assertTrue(entity1.isPersisted());
        assertEquals(0L, entity1.getVersion());
        assertTrue(entity1.isEqual(entity0));
    }

    @Test
    @Sql("/sql/contact.sql")
    void saveContactUniqueConstraint() {
        final var entity = createWithName("Max Mustermann");
        assertThrows(DataIntegrityViolationException.class, () -> contactRepository.saveAndFlush(entity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void saveContactNotNullConstraint(final String name) {
        final var entity = createWithName(name);
        assertThrows(ConstraintViolationException.class, () -> contactRepository.saveAndFlush(entity));
    }
}
