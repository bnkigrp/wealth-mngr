package com.wealthmanager.adapter.rest.dto;

import java.util.List;

public record PortfolioSummaryDto(Long portfolioId, int holdingCount, List<CurrencySummaryDto> currencySummaries) {
}
