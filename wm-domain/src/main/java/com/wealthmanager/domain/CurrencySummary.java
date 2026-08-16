package com.wealthmanager.domain;

import java.math.BigDecimal;

public record CurrencySummary(
        String currency, BigDecimal marketValue, BigDecimal costBasis, BigDecimal gainLoss, BigDecimal gainLossPercent) {
}
