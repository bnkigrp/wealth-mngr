package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerOrder;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.OrderRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public class SyncOrdersUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final BrokerAccountRepositoryPort brokerAccountRepositoryPort;
    private final OrderRepositoryPort orderRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final BrokerPort brokerPort;
    private final Clock clock;

    public SyncOrdersUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            OrderRepositoryPort orderRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.brokerAccountRepositoryPort = brokerAccountRepositoryPort;
        this.orderRepositoryPort = orderRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.brokerPort = brokerPort;
        this.clock = clock;
    }

    public List<Order> syncOrders(Long portfolioId, Long brokerAccountId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));
        BrokerAccount brokerAccount = brokerAccountRepositoryPort
                .findById(brokerAccountId)
                .orElseThrow(() -> new NotFoundException("Broker account not found: " + brokerAccountId));
        if (brokerAccount.accessToken() == null) {
            throw new ConflictException("Broker account is not connected: " + brokerAccountId);
        }

        List<BrokerOrder> brokerOrders = brokerPort.fetchOrders(brokerAccount.accessToken());
        Instant now = clock.instant();

        return brokerOrders.stream()
                .map(brokerOrder -> syncOne(portfolioId, brokerOrder, now))
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<Order> syncOne(Long portfolioId, BrokerOrder brokerOrder, Instant now) {
        Optional<Security> security = securityRepositoryPort.findByExchangeAndSymbol(
                brokerOrder.exchange(), brokerOrder.tradingSymbol());
        if (security.isEmpty()) {
            return Optional.empty();
        }

        Optional<Order> existing = orderRepositoryPort.findByBrokerOrderId(brokerOrder.brokerOrderId());
        Order toSave = existing
                .map(current -> new Order(
                        current.id(),
                        current.portfolioId(),
                        security.get().id(),
                        brokerOrder.brokerOrderId(),
                        brokerOrder.transactionType(),
                        brokerOrder.orderType(),
                        brokerOrder.quantity(),
                        brokerOrder.price(),
                        brokerOrder.status(),
                        brokerOrder.placedAt(),
                        current.createdAt(),
                        now))
                .orElseGet(() -> new Order(
                        null,
                        portfolioId,
                        security.get().id(),
                        brokerOrder.brokerOrderId(),
                        brokerOrder.transactionType(),
                        brokerOrder.orderType(),
                        brokerOrder.quantity(),
                        brokerOrder.price(),
                        brokerOrder.status(),
                        brokerOrder.placedAt(),
                        now,
                        now));
        return Optional.of(orderRepositoryPort.save(toSave));
    }
}
