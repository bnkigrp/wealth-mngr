package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TradeDto(
        Long id,
        Long orderId,
        Long portfolioId,
        Long securityId,
        String brokerTradeId,
        TransactionType transactionType,
        BigDecimal quantity,
        MoneyDto price,
        Instant tradedAt,
        Instant createdAt,
        Instant updatedAt) {
}
