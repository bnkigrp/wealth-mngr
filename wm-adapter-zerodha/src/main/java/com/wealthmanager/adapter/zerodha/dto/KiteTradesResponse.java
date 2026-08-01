package com.wealthmanager.adapter.zerodha.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KiteTradesResponse(String status, List<Trade> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Trade(
            @JsonProperty("trade_id") String tradeId,
            @JsonProperty("order_id") String orderId,
            String tradingsymbol,
            String exchange,
            @JsonProperty("transaction_type") String transactionType,
            BigDecimal quantity,
            @JsonProperty("average_price") BigDecimal averagePrice,
            @JsonProperty("fill_timestamp") String fillTimestamp) {
    }
}
