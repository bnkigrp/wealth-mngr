package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Holding(
        Long id,
        Long portfolioId,
        Long securityId,
        BigDecimal quantity,
        Money averagePrice,
        Money lastPrice,
        Instant createdAt,
        Instant updatedAt) {
}
