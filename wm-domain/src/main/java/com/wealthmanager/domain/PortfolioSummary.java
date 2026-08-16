package com.wealthmanager.domain;

import java.util.List;

public record PortfolioSummary(Long portfolioId, int holdingCount, List<CurrencySummary> currencySummaries) {
}
