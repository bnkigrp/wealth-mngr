package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerHolding;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SyncHoldingsUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final HoldingRepositoryPort holdingRepositoryPort;
    private final SecurityService securityService;
    private final BrokerPort brokerPort;
    private final Clock clock;

    public SyncHoldingsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            SecurityService securityService,
            BrokerPort brokerPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.holdingRepositoryPort = holdingRepositoryPort;
        this.securityService = securityService;
        this.brokerPort = brokerPort;
        this.clock = clock;
    }

    public List<Holding> syncHoldings(Long portfolioId, Long brokerAccountId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));
        BrokerAccount brokerAccount = brokerAccountRepositoryPort
                .findById(brokerAccountId)
                .orElseThrow(() -> new NotFoundException("Broker account not found: " + brokerAccountId));
        if (brokerAccount.accessToken() == null) {
            throw new ConflictException("Broker account is not connected: " + brokerAccountId);
        }

        List<BrokerHolding> brokerHoldings = brokerPort.fetchHoldings(brokerAccount.accessToken());

        Map<Long, Holding> existingBySecurityId = holdingRepositoryPort.findByPortfolioId(portfolioId).stream()
                .collect(Collectors.toMap(Holding::securityId, Function.identity()));

        Instant now = clock.instant();
        return brokerHoldings.stream().map(brokerHolding -> {
            Security security = securityService.getOrCreateSecurity(
                    brokerHolding.isin(),
                    brokerHolding.tradingSymbol(),
                    brokerHolding.exchange(),
                    brokerHolding.tradingSymbol(),
                    AssetClass.EQUITY);
            Holding existing = existingBySecurityId.get(security.id());
            Holding toSave = existing == null
                    ? new Holding(
                            null,
                            portfolioId,
                            security.id(),
                            brokerHolding.quantity(),
                            brokerHolding.averagePrice(),
                            brokerHolding.lastPrice(),
                            now,
                            now)
                    : new Holding(
                            existing.id(),
                            portfolioId,
                            security.id(),
                            brokerHolding.quantity(),
                            brokerHolding.averagePrice(),
                            brokerHolding.lastPrice(),
                            existing.createdAt(),
                            now);
            return holdingRepositoryPort.save(toSave);
        }).toList();
    }
}
