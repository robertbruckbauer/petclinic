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
class PetGraphqlTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private PetRepository petRepository;

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void queryAllPet() {
        assertEquals(3, petRepository.count());
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allPet")
                        .addField(QPet.pet.name)
                        .addField(QPet.pet.sex)
                        .addField(QPet.pet.owner, s -> s
                                .addField(QOwner.owner.name))
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allPet")
                .entityList(Object.class)
                .hasSize(3);
        data.path("allPet[?(@.name == 'Odi')].sex")
                .hasValue()
                .entityList(String.class)
                .containsExactly("M");
        data.path("allPet[*].owner.name")
                .hasValue()
                .entityList(String.class)
                .containsExactly("Emma Milner", "Emma Milner", "Emma Milner");
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql"})
    void queryPetById() {
        final var entity = petRepository
                .findOne(QPet.pet.name.eq("Odi"))
                .orElseThrow();
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("petById")
                        .setArgument("id", entity.getId())
                        .addField(QPet.pet.id)
                        .addField(QPet.pet.name)
                        .addField(QPet.pet.born)
                        .addField(QPet.pet.species)
                        .addField(QPet.pet.sex)
                        .addField(QPet.pet.owner, s -> s
                                .addField(QOwner.owner.id)
                                .addField(QOwner.owner.name))
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("petById.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getId().toString());
        data.path("petById.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Odi");
        data.path("petById.born")
                .hasValue()
                .entity(String.class)
                .isEqualTo("2021-04-01");
        data.path("petById.species")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Dog");
        data.path("petById.sex")
                .hasValue()
                .entity(String.class)
                .isEqualTo("M");
        data.path("petById.owner.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getOwner().getId().toString());
        data.path("petById.owner.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Emma Milner");
    }

    @Test
    void queryPetByIdNotFound() {
        assertEquals(0, petRepository.count());
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("petById")
                        .setArgument("id", "c1111111-1111-beef-dead-beefdeadbeef")
                        .addField(QPet.pet.name)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("petById")
                .valueIsNull();
    }
}
