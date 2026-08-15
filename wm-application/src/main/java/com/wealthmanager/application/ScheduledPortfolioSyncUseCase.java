package com.wealthmanager.application;

import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.util.ArrayList;
import java.util.List;

public class ScheduledPortfolioSyncUseCase {

    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final SyncPortfolioUseCase syncPortfolioUseCase;

    public ScheduledPortfolioSyncUseCase(
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            PortfolioRepositoryPort portfolioRepositoryPort,
            SyncPortfolioUseCase syncPortfolioUseCase) {
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.syncPortfolioUseCase = syncPortfolioUseCase;
    }

    public List<SyncOutcome> syncAllConnectedAccounts() {
        List<SyncOutcome> outcomes = new ArrayList<>();
        for (BrokerAccount brokerAccount : brokerAccountRepositoryPort.findAllConnected()) {
            for (Portfolio portfolio : portfolioRepositoryPort.findByUserId(brokerAccount.userId())) {
                outcomes.add(syncOne(portfolio.id(), brokerAccount.id()));
            }
        }
        return outcomes;
    }

    private SyncOutcome syncOne(Long portfolioId, Long brokerAccountId) {
        try {
            syncPortfolioUseCase.syncPortfolio(portfolioId, brokerAccountId);
            return SyncOutcome.success(portfolioId, brokerAccountId);
        } catch (RuntimeException e) {
            return SyncOutcome.failure(portfolioId, brokerAccountId, e.getMessage());
        }
    }

    public record SyncOutcome(Long portfolioId, Long brokerAccountId, boolean success, String errorMessage) {

        static SyncOutcome success(Long portfolioId, Long brokerAccountId) {
            return new SyncOutcome(portfolioId, brokerAccountId, true, null);
        }

        static SyncOutcome failure(Long portfolioId, Long brokerAccountId, String errorMessage) {
            return new SyncOutcome(portfolioId, brokerAccountId, false, errorMessage);
        }
    }
}
