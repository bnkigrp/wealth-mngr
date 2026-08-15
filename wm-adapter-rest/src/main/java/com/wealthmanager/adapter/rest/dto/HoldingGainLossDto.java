package com.wealthmanager.adapter.rest.dto;

import java.math.BigDecimal;

public record HoldingGainLossDto(
        Long securityId,
        BigDecimal quantity,
        MoneyDto averagePrice,
        MoneyDto lastPrice,
        MoneyDto costBasis,
        MoneyDto marketValue,
        MoneyDto gainLoss,
        BigDecimal gainLossPercent) {
}
