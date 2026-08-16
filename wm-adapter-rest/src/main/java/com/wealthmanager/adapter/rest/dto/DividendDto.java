package com.wealthmanager.adapter.rest.dto;

import java.time.Instant;
import java.time.LocalDate;

public record DividendDto(
        Long id, Long portfolioId, Long securityId, MoneyDto amount, LocalDate paymentDate, Instant createdAt, Instant updatedAt) {
}
