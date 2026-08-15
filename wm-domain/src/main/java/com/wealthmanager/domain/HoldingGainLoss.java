package com.wealthmanager.domain;

import java.math.BigDecimal;

public record HoldingGainLoss(
        Long securityId,
        BigDecimal quantity,
        Money averagePrice,
        Money lastPrice,
        Money costBasis,
        Money marketValue,
        Money gainLoss,
        BigDecimal gainLossPercent) {
}
