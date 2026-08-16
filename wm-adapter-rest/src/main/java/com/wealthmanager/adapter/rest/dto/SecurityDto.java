package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import java.time.Instant;

public record SecurityDto(
        Long id,
        String isin,
        String symbol,
        Exchange exchange,
        String name,
        AssetClass assetClass,
        Instant createdAt,
        Instant updatedAt) {
}
