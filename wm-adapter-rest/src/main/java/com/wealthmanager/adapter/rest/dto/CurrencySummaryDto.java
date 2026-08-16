package com.wealthmanager.adapter.rest.dto;

import java.math.BigDecimal;

public record CurrencySummaryDto(
        String currency, BigDecimal marketValue, BigDecimal costBasis, BigDecimal gainLoss, BigDecimal gainLossPercent) {
}
