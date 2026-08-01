package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record BrokerOrder(
        String brokerOrderId,
        String tradingSymbol,
        Exchange exchange,
        TransactionType transactionType,
        OrderType orderType,
        BigDecimal quantity,
        Money price,
        OrderStatus status,
        Instant placedAt) {
}
