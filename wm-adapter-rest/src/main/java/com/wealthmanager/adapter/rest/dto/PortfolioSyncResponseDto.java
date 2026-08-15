package com.wealthmanager.adapter.rest.dto;

import java.util.List;

public record PortfolioSyncResponseDto(
        List<HoldingDto> holdings, List<PositionDto> positions, List<OrderDto> orders, List<TradeDto> trades) {
}
