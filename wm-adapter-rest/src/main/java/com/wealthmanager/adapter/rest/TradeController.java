package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.AddTradeRequest;
import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.SyncTradesRequest;
import com.wealthmanager.adapter.rest.dto.TradeDto;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapper;
import com.wealthmanager.adapter.rest.mapper.TradeDtoMapper;
import com.wealthmanager.application.SyncTradesUseCase;
import com.wealthmanager.application.TradeService;
import com.wealthmanager.domain.Trade;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TradeController {

    private final TradeService tradeService;
    private final SyncTradesUseCase syncTradesUseCase;
    private final TradeDtoMapper tradeDtoMapper;
    private final MoneyDtoMapper moneyDtoMapper;

    public TradeController(
            TradeService tradeService,
            SyncTradesUseCase syncTradesUseCase,
            TradeDtoMapper tradeDtoMapper,
            MoneyDtoMapper moneyDtoMapper) {
        this.tradeService = tradeService;
        this.syncTradesUseCase = syncTradesUseCase;
        this.tradeDtoMapper = tradeDtoMapper;
        this.moneyDtoMapper = moneyDtoMapper;
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/trades")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TradeDto> addTrade(
            @PathVariable Long portfolioId, @Valid @RequestBody AddTradeRequest request) {
        Trade trade = tradeService.addTrade(
                portfolioId,
                request.securityId(),
                request.orderId(),
                request.brokerTradeId(),
                request.transactionType(),
                request.quantity(),
                moneyDtoMapper.toDomain(request.price()),
                request.tradedAt());
        return ApiResponse.success(tradeDtoMapper.toDto(trade), "Trade added successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/trades")
    public ApiResponse<List<TradeDto>> listTrades(@PathVariable Long portfolioId) {
        List<TradeDto> trades = tradeService.listTrades(portfolioId).stream().map(tradeDtoMapper::toDto).toList();
        return ApiResponse.success(trades, "Trades retrieved successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/trades/sync")
    public ApiResponse<List<TradeDto>> syncTrades(
            @PathVariable Long portfolioId, @Valid @RequestBody SyncTradesRequest request) {
        List<TradeDto> trades = syncTradesUseCase.syncTrades(portfolioId, request.brokerAccountId()).stream()
                .map(tradeDtoMapper::toDto)
                .toList();
        return ApiResponse.success(trades, "Trades synced successfully.");
    }
}
