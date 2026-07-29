package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Position(
        Long id,
        Long portfolioId,
        Long securityId,
        PositionType positionType,
        BigDecimal quantity,
        Money averagePrice,
        Money lastPrice,
        Instant createdAt,
        Instant updatedAt) {
}
