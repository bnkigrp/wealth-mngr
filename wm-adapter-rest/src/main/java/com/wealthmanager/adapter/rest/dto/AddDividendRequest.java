package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AddDividendRequest(
        @NotNull Long securityId, @NotNull @Valid MoneyDto amount, @NotNull LocalDate paymentDate) {
}
