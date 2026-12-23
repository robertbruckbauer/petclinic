package esy.backend.location;

import esy.api.location.QLocation;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@GraphqlTest
class LocationGraphqlTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private LocationRepository locationRepository;

    @Test
    @Sql("/sql/location.sql")
    void queryCountLocation() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("countLocation")
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("countLocation")
                .hasValue()
                .entity(Integer.class)
                .isEqualTo(3);
        assertEquals(3, locationRepository.count());
    }

    @Test
    @Sql("/sql/location.sql")
    void queryLocationById() {
        final var entity = locationRepository
                .findOne(QLocation.location.externalId.eq("POS-A"))
                .orElseThrow();
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("locationById")
                        .setArgument("id", entity.getId())
                        .addField(QLocation.location.id)
                        .addField(QLocation.location.externalId)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("locationById.id")
                .hasValue()
                .entity(String.class)
                .isEqualTo(entity.getId().toString());
        data.path("locationById.externalId")
                .hasValue()
                .entity(String.class)
                .isEqualTo("POS-A");
    }
}
