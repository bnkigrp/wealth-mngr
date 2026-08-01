package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerTrade;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.OrderRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.TradeRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class SyncTradesUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final TradeRepositoryPort tradeRepositoryPort;
    private final OrderRepositoryPort orderRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final BrokerPort brokerPort;
    private final Clock clock;

    public SyncTradesUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            TradeRepositoryPort tradeRepositoryPort,
            OrderRepositoryPort orderRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.tradeRepositoryPort = tradeRepositoryPort;
        this.orderRepositoryPort = orderRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.brokerPort = brokerPort;
        this.clock = clock;
    }

    public List<Trade> syncTrades(Long portfolioId, Long brokerAccountId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));
        BrokerAccount brokerAccount = brokerAccountRepositoryPort
                .findById(brokerAccountId)
                .orElseThrow(() -> new NotFoundException("Broker account not found: " + brokerAccountId));
        if (brokerAccount.accessToken() == null) {
            throw new ConflictException("Broker account is not connected: " + brokerAccountId);
        }

        List<BrokerTrade> brokerTrades = brokerPort.fetchTrades(brokerAccount.accessToken());
        Instant now = clock.instant();

        return brokerTrades.stream()
                .map(brokerTrade -> syncOne(portfolioId, brokerTrade, now))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<Trade> syncOne(Long portfolioId, BrokerTrade brokerTrade, Instant now) {
        Optional<Security> security = securityRepositoryPort.findByExchangeAndSymbol(
                brokerTrade.exchange(), brokerTrade.tradingSymbol());
        if (security.isEmpty()) {
            return Optional.empty();
        }

        Long orderId = orderRepositoryPort
                .findByBrokerOrderId(brokerTrade.brokerOrderId())
                .map(order -> order.id())
                .orElse(null);

        Optional<Trade> existing = tradeRepositoryPort.findByBrokerTradeId(brokerTrade.brokerTradeId());
        Trade toSave = existing
                .map(current -> new Trade(
                        current.id(),
                        orderId,
                        current.portfolioId(),
                        security.get().id(),
                        brokerTrade.brokerTradeId(),
                        brokerTrade.transactionType(),
                        brokerTrade.quantity(),
                        brokerTrade.price(),
                        brokerTrade.tradedAt(),
                        current.createdAt(),
                        now))
                .orElseGet(() -> new Trade(
                        null,
                        orderId,
                        portfolioId,
                        security.get().id(),
                        brokerTrade.brokerTradeId(),
                        brokerTrade.transactionType(),
                        brokerTrade.quantity(),
                        brokerTrade.price(),
                        brokerTrade.tradedAt(),
                        now,
                        now));
        return Optional.of(tradeRepositoryPort.save(toSave));
    }
}
