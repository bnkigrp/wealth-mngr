package com.wealthmanager.domain;

import java.time.Instant;

public record BrokerQuote(
        String tradingSymbol, Exchange exchange, Money lastPrice, Money previousClose, Instant asOf) {
}
