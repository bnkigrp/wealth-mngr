package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

public record AddOrderRequest(
        @NotNull Long securityId,
        @NotBlank String brokerOrderId,
        @NotNull TransactionType transactionType,
        @NotNull OrderType orderType,
        @NotNull @Positive BigDecimal quantity,
        @Valid MoneyDto price,
        @NotNull OrderStatus status,
        @NotNull Instant placedAt) {
}
