package com.wealthmanager.adapter.zerodha.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KiteOrdersResponse(String status, List<Order> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Order(
            @JsonProperty("order_id") String orderId,
            String tradingsymbol,
            String exchange,
            @JsonProperty("transaction_type") String transactionType,
            @JsonProperty("order_type") String orderType,
            BigDecimal quantity,
            BigDecimal price,
            String status,
            @JsonProperty("order_timestamp") String orderTimestamp) {
    }
}
