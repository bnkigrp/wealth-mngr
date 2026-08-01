package com.wealthmanager.adapter.zerodha.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KiteHoldingsResponse(String status, List<Holding> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Holding(
            String tradingsymbol,
            String exchange,
            String isin,
            BigDecimal quantity,
            @JsonProperty("average_price") BigDecimal averagePrice,
            @JsonProperty("last_price") BigDecimal lastPrice) {
    }
}
