package com.wealthmanager.bootstrap.config;

import com.wealthmanager.application.PortfolioService;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PositionRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.UserRepositoryPort;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationServiceConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public PortfolioService portfolioService(
            UserRepositoryPort userRepositoryPort,
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            PositionRepositoryPort positionRepositoryPort,
            Clock clock) {
        return new PortfolioService(
                userRepositoryPort,
                portfolioRepositoryPort,
                securityRepositoryPort,
                holdingRepositoryPort,
                positionRepositoryPort,
                clock);
    }
}
