package com.wealthmanager.domain;

import java.math.BigDecimal;

public record AssetClassAllocation(
        AssetClass assetClass, String currency, BigDecimal marketValue, BigDecimal percentOfCurrency) {
}
