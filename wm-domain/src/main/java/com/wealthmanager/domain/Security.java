package com.wealthmanager.domain;

import java.time.Instant;

public record Security(
        Long id,
        String isin,
        String symbol,
        Exchange exchange,
        String name,
        AssetClass assetClass,
        Instant createdAt,
        Instant updatedAt) {
}
