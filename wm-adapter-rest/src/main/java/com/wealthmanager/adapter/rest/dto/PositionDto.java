package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.PositionType;
import java.math.BigDecimal;
import java.time.Instant;

public record PositionDto(
        Long id,
        Long portfolioId,
        Long securityId,
        PositionType positionType,
        BigDecimal quantity,
        MoneyDto averagePrice,
        MoneyDto lastPrice,
        Instant createdAt,
        Instant updatedAt) {
}
