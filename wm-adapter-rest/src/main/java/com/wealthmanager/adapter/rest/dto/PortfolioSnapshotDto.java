package com.wealthmanager.adapter.rest.dto;

import java.time.Instant;
import java.time.LocalDate;

public record PortfolioSnapshotDto(
        Long id,
        Long portfolioId,
        LocalDate snapshotDate,
        MoneyDto totalValue,
        MoneyDto totalInvestment,
        MoneyDto totalPnl,
        Instant createdAt) {
}
