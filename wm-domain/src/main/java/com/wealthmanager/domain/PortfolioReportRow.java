package com.wealthmanager.domain;

import java.math.BigDecimal;

public record PortfolioReportRow(
        String symbol,
        String securityName,
        BigDecimal quantity,
        Money averagePrice,
        Money lastPrice,
        Money costBasis,
        Money marketValue,
        Money gainLoss,
        BigDecimal gainLossPercent) {
}
