package esy.backend.visit;

import esy.api.visit.QVisit;
import esy.graphql.GraphqlBuilder;
import esy.spring.GraphqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@GraphqlTest
class VisitGraphqlTest {

    static final String PET_ID = "c2222222-2222-beef-dead-beefdeadbeef";
    static final String VET_ID = "d1111111-1111-beef-dead-beefdeadbeef";

    @Autowired
    private GraphQlTester graphQlTester;

    @Autowired
    private VisitRepository visitRepository;

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void queryCountVisit() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("countVisit")
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("countVisit")
                .hasValue()
                .entity(Integer.class)
                .isEqualTo(3);
        assertEquals(3, visitRepository.count());
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void queryAllVisitAt() {
        final var date = "2021-04-21";
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allVisitAt")
                        .setArgument("date", date)
                        .addField(QVisit.visit.date)
                        .addField(QVisit.visit.time)
                        .addField(QVisit.visit.text)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allVisitAt")
                .entityList(Object.class)
                .hasSize(1);
        data.path("allVisitAt[0].date")
                .hasValue()
                .entity(String.class)
                .isEqualTo(date);
        data.path("allVisitAt[0].time")
                .hasValue()
                .entity(String.class)
                .isEqualTo("11:00:00");
        data.path("allVisitAt[0].text")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Check-up");
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void queryAllVisitByPetId() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allVisitByPetId")
                        .setArgument("id", PET_ID)
                        .addField(QVisit.visit.date)
                        .addField(QVisit.visit.text)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allVisitByPetId")
                .entityList(Object.class)
                .hasSize(2);
        data.path("allVisitByPetId[0].text")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Check-up");
        data.path("allVisitByPetId[1].text")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Walk-in");
    }

    @Test
    @Sql({"/sql/owner.sql", "/sql/pet.sql", "/sql/vet.sql", "/sql/visit.sql"})
    void queryAllVisitByVetId() {
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allVisitByVetId")
                        .setArgument("id", VET_ID)
                        .addField(QVisit.visit.date)
                        .addField(QVisit.visit.text)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allVisitByVetId")
                .entityList(Object.class)
                .hasSize(1);
        data.path("allVisitByVetId[0].text")
                .hasValue()
                .entity(String.class)
                .isEqualTo("Vaccination");
    }

    @Test
    void queryAllVisitAtNoElement() {
        assertEquals(0, visitRepository.count());
        final var data = graphQlTester.document(GraphqlBuilder
                        .query("allVisitAt")
                        .setArgument("date", "2021-04-21")
                        .addField(QVisit.visit.text)
                        .writeJson())
                .execute();
        assertNotNull(data);
        data.path("allVisitAt")
                .entityList(Object.class)
                .hasSize(0);
    }
}
