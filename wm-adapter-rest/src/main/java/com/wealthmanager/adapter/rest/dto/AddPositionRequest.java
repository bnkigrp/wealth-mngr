package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.PositionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record AddPositionRequest(
        @NotNull Long securityId,
        @NotNull PositionType positionType,
        @NotNull @Positive BigDecimal quantity,
        @NotNull @Valid MoneyDto averagePrice,
        @NotNull @Valid MoneyDto lastPrice) {
}
