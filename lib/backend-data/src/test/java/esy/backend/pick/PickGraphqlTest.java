package esy.backend.pick;

import esy.api.pick.QPick;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@GraphqlTest
class PickGraphqlTest {

    static final String PICK_ART = "TEST";

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private PickRepository pickRepository;

    @Test
    @Sql("/sql/enum.sql")
    void queryAllPick() {
        assertEquals(3, pickRepository.count(PICK_ART));
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allPick")
                        .setArgument("art", PICK_ART)
                        .addField(QPick.pick.name)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allPick[*].name")
                .hasValue()
                .entityList(String.class)
                .containsExactly("A", "B", "C");
    }

    @Test
    void queryAllPickNoElement() {
        assertEquals(0, pickRepository.count(PICK_ART));
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allPick")
                        .setArgument("art", PICK_ART)
                        .addField(QPick.pick.name)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allPick")
                .entityList(Object.class)
                .hasSize(0);
    }
}
