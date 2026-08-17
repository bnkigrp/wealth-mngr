package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerQuote;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.util.List;

public class GetPortfolioLiveQuotesUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final HoldingRepositoryPort holdingRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final BrokerPort brokerPort;

    public GetPortfolioLiveQuotesUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.holdingRepositoryPort = holdingRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.brokerPort = brokerPort;
    }

    public List<BrokerQuote> getLiveQuotes(Long portfolioId, Long brokerAccountId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));
        BrokerAccount brokerAccount = brokerAccountRepositoryPort
                .findById(brokerAccountId)
                .orElseThrow(() -> new NotFoundException("Broker account not found: " + brokerAccountId));
        if (brokerAccount.accessToken() == null) {
            throw new ConflictException("Broker account is not connected: " + brokerAccountId);
        }

        List<Security> securities = holdingRepositoryPort.findByPortfolioId(portfolioId).stream()
                .map(Holding::securityId)
                .map(securityId -> securityRepositoryPort
                        .findById(securityId)
                        .orElseThrow(() -> new NotFoundException("Security not found: " + securityId)))
                .toList();

        return brokerPort.fetchQuotes(brokerAccount.accessToken(), securities);
    }
}
