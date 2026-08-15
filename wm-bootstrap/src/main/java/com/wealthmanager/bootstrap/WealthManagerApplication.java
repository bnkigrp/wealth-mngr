package com.wealthmanager.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.wealthmanager")
@EntityScan(basePackages = "com.wealthmanager.adapter.postgres")
@EnableJpaRepositories(basePackages = "com.wealthmanager.adapter.postgres")
@EnableScheduling
public class WealthManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WealthManagerApplication.class, args);
    }
}
