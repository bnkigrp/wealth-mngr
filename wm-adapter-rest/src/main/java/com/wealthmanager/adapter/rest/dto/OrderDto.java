package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record OrderDto(
        Long id,
        Long portfolioId,
        Long securityId,
        String brokerOrderId,
        TransactionType transactionType,
        OrderType orderType,
        BigDecimal quantity,
        MoneyDto price,
        OrderStatus status,
        Instant placedAt,
        Instant createdAt,
        Instant updatedAt) {
}
