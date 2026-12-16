package esy.app.basis;

import esy.api.basis.QEnum;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@GraphqlTest
class EnumGraphqlTest {

    static final String ENUM_ART = "TEST";

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private EnumRepository enumRepository;

    @Test
    @Sql("/sql/enum.sql")
    void queryAllEnum() {
        assertEquals(3, enumRepository.count(ENUM_ART));
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allEnum")
                        .setArgument("art", ENUM_ART)
                        .addField(QEnum.enum$.name)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allEnum[*].name")
                .hasValue()
                .entityList(String.class)
                .containsExactly("A", "B", "C");
    }

    @Test
    void queryAllEnumNoElement() {
        assertEquals(0, enumRepository.count(ENUM_ART));
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allEnum")
                        .setArgument("art", ENUM_ART)
                        .addField(QEnum.enum$.name)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allEnum")
                .entityList(Object.class)
                .hasSize(0);
    }
}
