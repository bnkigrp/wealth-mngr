package com.wealthmanager.bootstrap.scheduler;

import com.wealthmanager.application.ScheduledPortfolioSyncUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "wealthmanager.sync.enabled", havingValue = "true", matchIfMissing = true)
public class PortfolioSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(PortfolioSyncScheduler.class);

    private final ScheduledPortfolioSyncUseCase scheduledPortfolioSyncUseCase;

    public PortfolioSyncScheduler(ScheduledPortfolioSyncUseCase scheduledPortfolioSyncUseCase) {
        this.scheduledPortfolioSyncUseCase = scheduledPortfolioSyncUseCase;
    }

    @Scheduled(
            fixedDelayString = "${wealthmanager.sync.fixed-delay-ms:900000}",
            initialDelayString = "${wealthmanager.sync.initial-delay-ms:900000}")
    public void syncAllConnectedAccounts() {
        var outcomes = scheduledPortfolioSyncUseCase.syncAllConnectedAccounts();
        long failures = outcomes.stream().filter(outcome -> !outcome.success()).count();
        log.info("Scheduled portfolio sync completed: {} synced, {} failed", outcomes.size() - failures, failures);
        outcomes.stream()
                .filter(outcome -> !outcome.success())
                .forEach(outcome -> log.warn(
                        "Scheduled sync failed for portfolio {} / broker account {}: {}",
                        outcome.portfolioId(),
                        outcome.brokerAccountId(),
                        outcome.errorMessage()));
    }
}
