package com.wealthmanager.adapter.rest.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record HoldingDto(
        Long id,
        Long portfolioId,
        Long securityId,
        BigDecimal quantity,
        MoneyDto averagePrice,
        MoneyDto lastPrice,
        Instant createdAt,
        Instant updatedAt) {
}
