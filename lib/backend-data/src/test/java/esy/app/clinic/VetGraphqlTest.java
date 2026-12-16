package esy.app.clinic;

import esy.api.clinic.QVet;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@GraphqlTest
class VetGraphqlTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private VetRepository vetRepository;

    @Test
    @Sql("/sql/vet.sql")
    void queryAllVet() {
        assertEquals(3, vetRepository.count());
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allVet")
                        .addField(QVet.vet.name)
                        .addField(QVet.vet.allSkill)
                        .addField(QVet.vet.allSpecies)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allVet")
                .entityList(Object.class)
                .hasSize(3);
        data.path("allVet[?(@.name == 'Alex Fleming')].allSkill[*]")
                .hasValue()
                .entityList(String.class)
                .containsExactly("Dentistry", "Surgery");
        data.path("allVet[?(@.name == 'Alex Fleming')].allSpecies[*]")
                .hasValue()
                .entityList(String.class)
                .containsExactly("Cat", "Dog");
    }

    @Test
    @Sql("/sql/vet.sql")
    void queryVetById() {
        final var entity = vetRepository
                .findOne(QVet.vet.name.eq("Alex Fleming"))
                .orElseThrow();
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("vetById")
                        .setArgument("id", entity.getId())
                        .addField(QVet.vet.id)
                        .addField(QVet.vet.name)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("vetById.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getId().toString());
        data.path("vetById.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Alex Fleming");
    }

    @Test
    @Sql("/sql/vet.sql")
    void queryVetByName() {
        final var name = "Phillip Dick";
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("vetByName")
                        .setArgument("name", name)
                        .addField(QVet.vet.name)
                        .addField(QVet.vet.allSkill)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("vetByName.name")
                .hasValue()
                .entity(String.class)
                .isEqualTo(name);
        data.path("vetByName.allSkill")
                .entityList(String.class)
                .hasSize(0);
    }
}
