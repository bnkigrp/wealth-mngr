package com.wealthmanager.adapter.zerodha.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KitePositionsResponse(String status, Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(List<Position> net, List<Position> day) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Position(
            String tradingsymbol,
            String exchange,
            BigDecimal quantity,
            @JsonProperty("average_price") BigDecimal averagePrice,
            @JsonProperty("last_price") BigDecimal lastPrice) {
    }
}
