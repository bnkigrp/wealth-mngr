package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

public record AddTradeRequest(
        @NotNull Long securityId,
        Long orderId,
        @NotBlank String brokerTradeId,
        @NotNull TransactionType transactionType,
        @NotNull @Positive BigDecimal quantity,
        @NotNull @Valid MoneyDto price,
        @NotNull Instant tradedAt) {
}
