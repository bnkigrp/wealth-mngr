package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.ports.OrderRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class OrderService {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final OrderRepositoryPort orderRepositoryPort;
    private final Clock clock;

    public OrderService(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            OrderRepositoryPort orderRepositoryPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.orderRepositoryPort = orderRepositoryPort;
        this.clock = clock;
    }

    public Order addOrder(
            Long portfolioId,
            Long securityId,
            String brokerOrderId,
            TransactionType transactionType,
            OrderType orderType,
            BigDecimal quantity,
            Money price,
            OrderStatus status,
            Instant placedAt) {
        requirePortfolio(portfolioId);
        requireSecurity(securityId);

        Instant now = clock.instant();
        return orderRepositoryPort.save(new Order(
                null,
                portfolioId,
                securityId,
                brokerOrderId,
                transactionType,
                orderType,
                quantity,
                price,
                status,
                placedAt,
                now,
                now));
    }

    public List<Order> listOrders(Long portfolioId) {
        requirePortfolio(portfolioId);
        return orderRepositoryPort.findByPortfolioId(portfolioId);
    }

    private void requirePortfolio(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));
    }

    private void requireSecurity(Long securityId) {
        securityRepositoryPort
                .findById(securityId)
                .orElseThrow(() -> new NotFoundException("Security not found: " + securityId));
    }
}
