package com.wealthmanager.domain;

import java.time.Instant;
import java.time.LocalDate;

public record PortfolioSnapshot(
        Long id,
        Long portfolioId,
        LocalDate snapshotDate,
        Money totalValue,
        Money totalInvestment,
        Money totalPnl,
        Instant createdAt) {
}
