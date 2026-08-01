package com.wealthmanager.adapter.zerodha.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KiteMarginsResponse(String status, Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(Segment equity, Segment commodity) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Segment(BigDecimal net, Available available, Utilised utilised) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Available(BigDecimal cash) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Utilised(BigDecimal debits) {
    }
}
