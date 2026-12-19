package esy.migrate;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MigrateRunnerTest {

    private static final String PASSWORD = "secret";

    private static Map<String, String> env(final String url) {
        final var allEnv = new HashMap<String, String>();
        allEnv.put("DATABASE_SCHEMA", "petclinic");
        allEnv.put("SPRING_DATASOURCE_URL", url);
        allEnv.put("SPRING_DATASOURCE_USERNAME", "SA");
        allEnv.put("SPRING_DATASOURCE_PASSWORD", PASSWORD);
        allEnv.put("SPRING_LIQUIBASE_CHANGE_LOG", "liquibase/changelog.xml");
        return allEnv;
    }

    private static String memUrl(final String name) {
        return "jdbc:hsqldb:mem:" + name;
    }

    @Test
    void missingRequiredVariableReportsNameAndDoesNotConnect() {
        final var name = "missing" + UUID.randomUUID().toString().replace("-", "");
        final var allEnv = env(memUrl(name));
        allEnv.remove("SPRING_DATASOURCE_USERNAME");
        final var err = new ByteArrayOutputStream();
        final var originalErr = System.err;
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
        final int status;
        try {
            status = MigrateRunner.run(allEnv);
        } finally {
            System.setErr(originalErr);
        }
        assertEquals(MigrateRunner.EXIT_FAILURE, status);
        assertTrue(err.toString(StandardCharsets.UTF_8).contains("SPRING_DATASOURCE_USERNAME"));
        // ifexists=true fails when the in-memory database was never created, i.e. no connection was attempted.
        assertThrows(SQLException.class,
                () -> DriverManager.getConnection(memUrl(name) + ";ifexists=true", "SA", PASSWORD));
    }

    @Test
    void blankRequiredVariableIsTreatedAsMissing() {
        final var allEnv = env(memUrl("blank"));
        allEnv.put("DATABASE_SCHEMA", " ");
        assertEquals(MigrateRunner.EXIT_FAILURE, MigrateRunner.run(allEnv));
    }

    @Test
    void unreachableDatabaseFails() {
        assertEquals(MigrateRunner.EXIT_FAILURE, MigrateRunner.run(env("jdbc:unknown:nowhere")));
    }

    @Test
    void successfulRunCreatesSchemaAndAppliesChangelog() throws SQLException {
        final var name = "success" + UUID.randomUUID().toString().replace("-", "");
        final var url = memUrl(name);
        try (final var keepAlive = DriverManager.getConnection(url, "SA", PASSWORD)) {
            assertEquals(MigrateRunner.EXIT_OK, MigrateRunner.run(env(url)));
            try (final var statement = keepAlive.createStatement();
                    final var result = statement.executeQuery(
                            "SELECT COUNT(*) FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME = 'petclinic'")) {
                assertTrue(result.next());
                assertEquals(1, result.getInt(1));
            }
            try (final var statement = keepAlive.createStatement();
                    final var result = statement.executeQuery("SELECT COUNT(*) FROM PUBLIC.DATABASECHANGELOG")) {
                assertTrue(result.next());
                assertTrue(result.getInt(1) > 0);
            }
        }
    }
}
