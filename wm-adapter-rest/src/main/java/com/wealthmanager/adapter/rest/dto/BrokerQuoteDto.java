package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.Exchange;
import java.time.Instant;

public record BrokerQuoteDto(
        String tradingSymbol, Exchange exchange, MoneyDto lastPrice, MoneyDto previousClose, Instant asOf) {
}
