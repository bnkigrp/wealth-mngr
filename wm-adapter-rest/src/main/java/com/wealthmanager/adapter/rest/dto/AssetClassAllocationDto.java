package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.AssetClass;
import java.math.BigDecimal;

public record AssetClassAllocationDto(
        AssetClass assetClass, String currency, BigDecimal marketValue, BigDecimal percentOfCurrency) {
}
