package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
class FlywayMigrationTest {

    @Container
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.10");

    @Test
    void migratesAllExpectedTables() throws Exception {
        Flyway flyway = Flyway.configure()
                .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                .load();

        int applied = flyway.migrate().migrationsExecuted;
        assertThat(applied).isEqualTo(5);

        List<String> tables = new ArrayList<>();
        try (Connection connection = flyway.getConfiguration().getDataSource().getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(
                        "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'")) {
            while (resultSet.next()) {
                tables.add(resultSet.getString("table_name"));
            }
        }

        assertThat(tables).containsExactlyInAnyOrder(
                "flyway_schema_history",
                "user_account",
                "broker_account",
                "security",
                "portfolio",
                "holding",
                "position",
                "order_history",
                "trade",
                "portfolio_snapshot",
                "dividend",
                "generated_report");
    }
}
