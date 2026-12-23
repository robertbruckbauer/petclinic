package esy.backend.contact;

import esy.api.contact.QContact;
import esy.api.shared.QAddress;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@GraphqlTest
class ContactGraphqlTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private ContactRepository contactRepository;

    @Test
    @Sql("/sql/contact.sql")
    void queryCountContact() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("countContact")
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("countContact")
                .hasValue()
                .entity(Integer.class)
                .isEqualTo(3);
        assertEquals(3, contactRepository.count());
    }

    @Test
    @Sql("/sql/contact.sql")
    void queryContactById() {
        final var entity = contactRepository
                .findOne(QContact.contact.name.eq("Max Mustermann"))
                .orElseThrow();
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("contactById")
                        .setArgument("id", entity.getId())
                        .addField(QContact.contact.id)
                        .addField(QContact.contact.name)
                        .addField(QContact.contact.title)
                        .addField(QContact.contact.address, s -> s
                                .addField(QAddress.address.street)
                                .addField(QAddress.address.zip)
                                .addField(QAddress.address.city)
                                .addField(QAddress.address.country))
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("contactById.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getId().toString());
        data.path("contactById.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getName());
        data.path("contactById.title")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getTitle());
        data.path("contactById.address.street")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getAddress().getStreet());
        data.path("contactById.address.zip")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getAddress().getZip());
        data.path("contactById.address.city")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getAddress().getCity());
        data.path("contactById.address.country")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getAddress().getCountry());
    }

    @Test
    @Sql("/sql/contact.sql")
    void queryAllContactByTitle() {
        final var title = "Dr.";
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allContactByTitle")
                        .setArgument("title", title)
                        .addField(QContact.contact.name)
                        .addField(QContact.contact.title)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allContactByTitle[0].name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Max Mustermann");
        data.path("allContactByTitle[0].title")
                .hasValue()
                .entity(String.class)
                .isEqualTo(title);
    }

    @Test
    @Sql("/sql/contact.sql")
    void queryContactByName() {
        final var name = "Mia Musterfrau";
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("contactByName")
                        .setArgument("name", name)
                        .addField(QContact.contact.name)
                        .addField(QContact.contact.title)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("contactByName.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo(name);
        data.path("contactByName.title")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Mag.");
    }
}
