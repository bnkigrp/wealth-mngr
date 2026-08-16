package com.wealthmanager.domain;

import java.time.Instant;
import java.util.List;

public record PortfolioReportData(
        Long portfolioId,
        String portfolioName,
        Instant generatedAt,
        List<PortfolioReportRow> rows,
        List<CurrencySummary> currencySummaries) {
}
