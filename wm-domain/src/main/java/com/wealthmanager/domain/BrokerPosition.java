package com.wealthmanager.domain;

import java.math.BigDecimal;

public record BrokerPosition(
        String tradingSymbol,
        Exchange exchange,
        PositionType positionType,
        BigDecimal quantity,
        Money averagePrice,
        Money lastPrice) {
}
