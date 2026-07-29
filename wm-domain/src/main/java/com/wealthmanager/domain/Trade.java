package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Trade(
        Long id,
        Long orderId,
        Long portfolioId,
        Long securityId,
        String brokerTradeId,
        TransactionType transactionType,
        BigDecimal quantity,
        Money price,
        Instant tradedAt,
        Instant createdAt,
        Instant updatedAt) {
}
