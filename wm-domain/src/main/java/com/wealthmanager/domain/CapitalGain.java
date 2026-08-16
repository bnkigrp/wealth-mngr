package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record CapitalGain(
        Long securityId,
        String symbol,
        String securityName,
        BigDecimal quantity,
        Money proceeds,
        Money costBasis,
        Money realizedGain,
        Instant tradedAt) {
}
