package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Order(
        Long id,
        Long portfolioId,
        Long securityId,
        String brokerOrderId,
        TransactionType transactionType,
        OrderType orderType,
        BigDecimal quantity,
        Money price,
        OrderStatus status,
        Instant placedAt,
        Instant createdAt,
        Instant updatedAt) {
}
