package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record BrokerTrade(
        String brokerTradeId,
        String brokerOrderId,
        String tradingSymbol,
        Exchange exchange,
        TransactionType transactionType,
        BigDecimal quantity,
        Money price,
        Instant tradedAt) {
}
