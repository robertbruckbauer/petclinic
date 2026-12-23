package esy.backend.pet;

import esy.api.pet.QPet;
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
    void queryCountPet() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("countPet")
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("countPet")
                .hasValue()
                .entity(Integer.class)
                .isEqualTo(3);
        assertEquals(3, petRepository.count());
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
