package com.wealthmanager.bootstrap;

import org.springframework.boot.SpringApplication;

public class TestWealthManagerApplication {

    public static void main(String[] args) {
        SpringApplication.from(WealthManagerApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
