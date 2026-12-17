package esy.migrate;

import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;

import java.sql.DriverManager;
import java.util.Map;

public final class MigrateRunner {

    static final int EXIT_OK = 0;
    static final int EXIT_FAILURE = 1;

    private MigrateRunner() {
    }

    public static void main(final String[] args) {
        System.exit(run(System.getenv()));
    }

    static int run(final Map<String, String> env) {
        try {
            final var schema = requireEnv(env, "DATABASE_SCHEMA");
            final var jdbcUrl = requireEnv(env, "SPRING_DATASOURCE_URL");
            final var username = requireEnv(env, "SPRING_DATASOURCE_USERNAME");
            final var password = requireEnv(env, "SPRING_DATASOURCE_PASSWORD");
            final var changeLog = requireEnv(env, "SPRING_LIQUIBASE_CHANGE_LOG");
            final var accessor = new ClassLoaderResourceAccessor(MigrateRunner.class.getClassLoader());
            try (final var connection = DriverManager.getConnection(jdbcUrl, username, password)) {
                try (final var statement = connection.createStatement()) {
                    final var sql = String.format("CREATE SCHEMA IF NOT EXISTS \"%s\"", schema);
                    System.out.println(sql);
                    statement.execute(sql);
                }
                final var database = DatabaseFactory.getInstance()
                        .findCorrectDatabaseImplementation(new JdbcConnection(connection));
                try (final var liquibase = new Liquibase(changeLog, accessor, database)) {
                    System.out.println(changeLog);
                    liquibase.update(new Contexts(), new LabelExpression());
                }
            }
            return EXIT_OK;
        } catch (Exception e) {
            System.err.println("Migration failed: " + e.getMessage());
            return EXIT_FAILURE;
        }
    }

    private static String requireEnv(final Map<String, String> env, final String name) {
        final var value = env.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable " + name + '.');
        }
        return value;
    }
}
