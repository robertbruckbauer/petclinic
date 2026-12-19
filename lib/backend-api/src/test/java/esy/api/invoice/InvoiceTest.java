package esy.api.invoice;

import esy.api.contact.Contact;
import esy.api.contact.QContact;
import esy.api.sale.SaleTest;
import esy.rest.JsonJpaBuilder;
import esy.rest.JsonJpaMapper;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("fast")
class InvoiceTest {

    static Contact createRecipient() {
        return JsonJpaBuilder.of(Contact.class)
                .setValue(QContact.contact.name, "Mia Musterfrau")
                .build();
    }

    static Invoice createWithTitle(@Nullable final String title) {
        return JsonJpaBuilder.of(Invoice.class)
                .setValue(QInvoice.invoice.title, title)
                .build()
                .setSale(SaleTest.createWithExternalId("APL445H"))
                .setRecipient(createRecipient());
    }

    @Test
    void equalsHashcodeToString() {
        final var title = "2026-0001";
        final var entity = createWithTitle(title);
        // Identisches Objekt
        assertTrue(entity.equals(entity));
        assertTrue(entity.isEqual(entity));
        assertEquals(entity.hashCode(), entity.hashCode());
        assertEquals(entity.toString(), entity.toString());
        // Gleiches Objekt
        final var clone = createWithTitle(title)
                .setSale(entity.getSale())
                .setRecipient(entity.getRecipient());
        assertNotSame(entity, clone);
        assertFalse(entity.equals(clone));
        assertTrue(entity.isEqual(clone));
        assertNotEquals(clone.hashCode(), entity.hashCode());
        assertNotEquals(clone.toString(), entity.toString());
        // Anderes Objekt
        final var other = createWithTitle("2026-0002");
        assertNotSame(entity, other);
        assertFalse(entity.equals(other));
        assertFalse(entity.isEqual(other));
        assertNotEquals(other.hashCode(), entity.hashCode());
        assertNotEquals(other.toString(), entity.toString());
        // Kein Objekt
        assertFalse(entity.equals(null));
        assertFalse(entity.isEqual(null));
        // Falsches Objekt
        assertFalse(entity.equals(this));
    }

    @Test
    void writeJson() {
        final var entity = createWithTitle("2026-0001");
        final var json = new JsonJpaMapper().parseJsonNode(entity.writeJson());
        assertFalse(json.at("/version").isMissingNode());
        assertFalse(json.at("/id").isMissingNode());
        assertFalse(json.at("/title").isMissingNode());
        assertTrue(json.at("/sale").isMissingNode());
        assertTrue(json.at("/recipient").isMissingNode());
    }

    @Test
    void withId() {
        final var entity0 = createWithTitle("2026-0001");
        assertNotNull(entity0.getId());
        assertNotNull(entity0.getTitle());
        assertNotNull(entity0.getSale());
        assertNotNull(entity0.getRecipient());
        final var entity1 = entity0.withId(entity0.getId());
        assertSame(entity0, entity1);
        assertTrue(entity0.isEqual(entity1));
        final var entity2 = entity0.withId(UUID.randomUUID());
        assertNotSame(entity0, entity2);
        assertTrue(entity0.isEqual(entity2));
    }

    @Test
    void jsonTitle() {
        final var title = "2026-0001";
        final var entity = createWithTitle(title);
        assertDoesNotThrow(entity::verify);
        assertEquals(title, entity.getTitle());
    }

    static Stream<Invoice> jsonTitleConstraints() {
        return Stream.of(
                createWithTitle(null),
                createWithTitle(""),
                createWithTitle(" "),
                createWithTitle("\t"),
                createWithTitle("\n"));
    }

    @ParameterizedTest
    @MethodSource
    void jsonTitleConstraints(final Invoice entity) {
        assertThrows(IllegalArgumentException.class, entity::verify);
    }

    @Test
    void jsonSale() {
        final var sale = SaleTest.createWithExternalId("C3PO");
        final var entity = createWithTitle("2026-0001").setSale(sale);
        assertDoesNotThrow(entity::verify);
        assertSame(sale, entity.getSale());
    }

    @Test
    void removeSaleUnsupported() {
        final var entity = createWithTitle("2026-0001");
        assertThrows(UnsupportedOperationException.class, entity::removeSale);
        assertNotNull(entity.getSale());
    }

    @Test
    void jsonRecipient() {
        final var recipient = createRecipient();
        final var entity = createWithTitle("2026-0001").setRecipient(recipient);
        assertDoesNotThrow(entity::verify);
        assertSame(recipient, entity.getRecipient());
    }
}
