package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSecurityRequest(
        @NotBlank @Size(min = 12, max = 12) String isin,
        @NotBlank String symbol,
        @NotNull Exchange exchange,
        @NotBlank String name,
        @NotNull AssetClass assetClass) {
}
