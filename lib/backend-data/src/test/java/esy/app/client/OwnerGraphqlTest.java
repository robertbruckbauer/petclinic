package esy.app.client;

import esy.api.client.QOwner;
import esy.api.client.QPet;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@GraphqlTest
class OwnerGraphqlTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private OwnerRepository ownerRepository;

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void queryAllOwner() {
        assertEquals(3, ownerRepository.count());
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allOwner")
                        .addField(QOwner.owner.name)
                        .addField(QOwner.owner.title)
                        .addField(QOwner.owner.allPet, s -> s
                                .addField(QPet.pet.name))
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allOwner")
                .entityList(Object.class)
                .hasSize(3);
        data.path("allOwner[?(@.name == 'Emma Milner')].title")
                .hasValue()
                .entityList(String.class)
                .containsExactly("Ms.");
        data.path("allOwner[?(@.name == 'Emma Milner')].allPet[*].name")
                .hasValue()
                .entityList(String.class)
                .hasSize(3);
    }

    @Test
    @Sql("/sql/owner.sql")
    void queryOwnerById() {
        final var entity = ownerRepository
                .findOne(QOwner.owner.name.eq("Emma Milner"))
                .orElseThrow();
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("ownerById")
                        .setArgument("id", entity.getId())
                        .addField(QOwner.owner.id)
                        .addField(QOwner.owner.name)
                        .addField(QOwner.owner.title)
                        .addField(QOwner.owner.address)
                        .addField(QOwner.owner.contact)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("ownerById.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getId().toString());
        data.path("ownerById.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getName());
        data.path("ownerById.title")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getTitle());
        data.path("ownerById.address")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getAddress());
        data.path("ownerById.contact")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getContact());
    }

    @Test
    @Sql("/sql/owner.sql")
    void queryOwnerByName() {
        final var name = "Toby Elsden";
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("ownerByName")
                        .setArgument("name", name)
                        .addField(QOwner.owner.name)
                        .addField(QOwner.owner.title)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("ownerByName.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo(name);
        data.path("ownerByName.title")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Mr.");
    }

    @Test
    void queryOwnerByNameNotFound() {
        assertEquals(0, ownerRepository.count());
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("ownerByName")
                        .setArgument("name", "Nobody")
                        .addField(QOwner.owner.name)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("ownerByName")
                .valueIsNull();
    }
}
