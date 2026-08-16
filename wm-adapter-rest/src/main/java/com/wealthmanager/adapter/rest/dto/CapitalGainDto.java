package com.wealthmanager.adapter.rest.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CapitalGainDto(
        Long securityId,
        String symbol,
        String securityName,
        BigDecimal quantity,
        MoneyDto proceeds,
        MoneyDto costBasis,
        MoneyDto realizedGain,
        Instant tradedAt) {
}
