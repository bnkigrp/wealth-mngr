package com.wealthmanager.adapter.zerodha.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KiteQuoteResponse(String status, Map<String, Quote> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Quote(String timestamp, @JsonProperty("last_price") BigDecimal lastPrice, Ohlc ohlc) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ohlc(BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close) {
    }
}
