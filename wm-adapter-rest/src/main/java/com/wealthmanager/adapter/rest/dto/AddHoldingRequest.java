package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record AddHoldingRequest(
        @NotNull Long securityId,
        @NotNull @Positive BigDecimal quantity,
        @NotNull @Valid MoneyDto averagePrice,
        @NotNull @Valid MoneyDto lastPrice) {
}
