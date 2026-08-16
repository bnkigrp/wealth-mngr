package com.wealthmanager.domain;

import java.time.Instant;
import java.util.List;

public record HistoricalReportData(
        Long portfolioId, String portfolioName, Instant generatedAt, List<PortfolioSnapshot> snapshots) {
}
