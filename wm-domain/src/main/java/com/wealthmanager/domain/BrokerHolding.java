package com.wealthmanager.domain;

import java.math.BigDecimal;

public record BrokerHolding(
        String isin, String tradingSymbol, Exchange exchange, BigDecimal quantity, Money averagePrice, Money lastPrice) {
}
