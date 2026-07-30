package com.wealthmanager.adapter.postgres;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.wealthmanager.adapter.postgres.entity")
@EnableJpaRepositories(basePackages = "com.wealthmanager.adapter.postgres.repository")
class PostgresAdapterTestApplication {
}
