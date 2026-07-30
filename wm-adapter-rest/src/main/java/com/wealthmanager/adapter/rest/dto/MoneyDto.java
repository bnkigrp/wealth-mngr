package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record MoneyDto(
        @NotNull @Positive BigDecimal amount, @NotNull @Size(min = 3, max = 3) String currency) {
}
