package com.wealthmanager.adapter.postgres;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(classes = PostgresAdapterTestApplication.class)
@ActiveProfiles("test")
abstract class AbstractPostgresAdapterTest {

    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17.10");

    static {
        postgres.start();
    }
}
