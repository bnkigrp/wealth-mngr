package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerPosition;
import com.wealthmanager.domain.Position;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PositionRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SyncPositionsUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final PositionRepositoryPort positionRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final BrokerPort brokerPort;
    private final Clock clock;

    public SyncPositionsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            PositionRepositoryPort positionRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.positionRepositoryPort = positionRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.brokerPort = brokerPort;
        this.clock = clock;
    }

    public List<Position> syncPositions(Long portfolioId, Long brokerAccountId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));
        BrokerAccount brokerAccount = brokerAccountRepositoryPort
                .findById(brokerAccountId)
                .orElseThrow(() -> new NotFoundException("Broker account not found: " + brokerAccountId));
        if (brokerAccount.accessToken() == null) {
            throw new ConflictException("Broker account is not connected: " + brokerAccountId);
        }

        List<BrokerPosition> brokerPositions = brokerPort.fetchPositions(brokerAccount.accessToken());

        Map<String, Position> existingByKey = positionRepositoryPort.findByPortfolioId(portfolioId).stream()
                .collect(Collectors.toMap(
                        position -> position.securityId() + ":" + position.positionType(), Function.identity()));

        Instant now = clock.instant();
        return brokerPositions.stream()
                .map(brokerPosition -> syncOne(portfolioId, brokerPosition, existingByKey, now))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<Position> syncOne(
            Long portfolioId, BrokerPosition brokerPosition, Map<String, Position> existingByKey, Instant now) {
        Optional<Security> security = securityRepositoryPort.findByExchangeAndSymbol(
                brokerPosition.exchange(), brokerPosition.tradingSymbol());
        if (security.isEmpty()) {
            return Optional.empty();
        }

        String key = security.get().id() + ":" + brokerPosition.positionType();
        Position existing = existingByKey.get(key);
        Position toSave = existing == null
                ? new Position(
                        null,
                        portfolioId,
                        security.get().id(),
                        brokerPosition.positionType(),
                        brokerPosition.quantity(),
                        brokerPosition.averagePrice(),
                        brokerPosition.lastPrice(),
                        now,
                        now)
                : new Position(
                        existing.id(),
                        portfolioId,
                        security.get().id(),
                        brokerPosition.positionType(),
                        brokerPosition.quantity(),
                        brokerPosition.averagePrice(),
                        brokerPosition.lastPrice(),
                        existing.createdAt(),
                        now);
        return Optional.of(positionRepositoryPort.save(toSave));
    }
}
