package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.AddHoldingRequest;
import com.wealthmanager.adapter.rest.dto.AddPositionRequest;
import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.CreatePortfolioRequest;
import com.wealthmanager.adapter.rest.dto.HoldingDto;
import com.wealthmanager.adapter.rest.dto.HoldingGainLossDto;
import com.wealthmanager.adapter.rest.dto.PortfolioDto;
import com.wealthmanager.adapter.rest.dto.PortfolioSyncResponseDto;
import com.wealthmanager.adapter.rest.dto.PositionDto;
import com.wealthmanager.adapter.rest.mapper.HoldingDtoMapper;
import com.wealthmanager.adapter.rest.mapper.HoldingGainLossDtoMapper;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapper;
import com.wealthmanager.adapter.rest.mapper.OrderDtoMapper;
import com.wealthmanager.adapter.rest.mapper.PortfolioDtoMapper;
import com.wealthmanager.adapter.rest.mapper.PositionDtoMapper;
import com.wealthmanager.adapter.rest.mapper.TradeDtoMapper;
import com.wealthmanager.adapter.rest.dto.SyncHoldingsRequest;
import com.wealthmanager.adapter.rest.dto.SyncPortfolioRequest;
import com.wealthmanager.adapter.rest.dto.SyncPositionsRequest;
import com.wealthmanager.application.CalculateGainLossUseCase;
import com.wealthmanager.application.CalculatePortfolioValueUseCase;
import com.wealthmanager.application.PortfolioService;
import com.wealthmanager.application.SyncHoldingsUseCase;
import com.wealthmanager.application.SyncPortfolioUseCase;
import com.wealthmanager.application.SyncPositionsUseCase;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Position;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final CalculatePortfolioValueUseCase calculatePortfolioValueUseCase;
    private final CalculateGainLossUseCase calculateGainLossUseCase;
    private final SyncHoldingsUseCase syncHoldingsUseCase;
    private final SyncPositionsUseCase syncPositionsUseCase;
    private final SyncPortfolioUseCase syncPortfolioUseCase;
    private final PortfolioDtoMapper portfolioDtoMapper;
    private final HoldingDtoMapper holdingDtoMapper;
    private final HoldingGainLossDtoMapper holdingGainLossDtoMapper;
    private final PositionDtoMapper positionDtoMapper;
    private final OrderDtoMapper orderDtoMapper;
    private final TradeDtoMapper tradeDtoMapper;
    private final MoneyDtoMapper moneyDtoMapper;

    public PortfolioController(
            PortfolioService portfolioService,
            CalculatePortfolioValueUseCase calculatePortfolioValueUseCase,
            CalculateGainLossUseCase calculateGainLossUseCase,
            SyncHoldingsUseCase syncHoldingsUseCase,
            SyncPositionsUseCase syncPositionsUseCase,
            SyncPortfolioUseCase syncPortfolioUseCase,
            PortfolioDtoMapper portfolioDtoMapper,
            HoldingDtoMapper holdingDtoMapper,
            HoldingGainLossDtoMapper holdingGainLossDtoMapper,
            PositionDtoMapper positionDtoMapper,
            OrderDtoMapper orderDtoMapper,
            TradeDtoMapper tradeDtoMapper,
            MoneyDtoMapper moneyDtoMapper) {
        this.portfolioService = portfolioService;
        this.calculatePortfolioValueUseCase = calculatePortfolioValueUseCase;
        this.calculateGainLossUseCase = calculateGainLossUseCase;
        this.syncHoldingsUseCase = syncHoldingsUseCase;
        this.syncPositionsUseCase = syncPositionsUseCase;
        this.syncPortfolioUseCase = syncPortfolioUseCase;
        this.portfolioDtoMapper = portfolioDtoMapper;
        this.holdingDtoMapper = holdingDtoMapper;
        this.holdingGainLossDtoMapper = holdingGainLossDtoMapper;
        this.positionDtoMapper = positionDtoMapper;
        this.orderDtoMapper = orderDtoMapper;
        this.tradeDtoMapper = tradeDtoMapper;
        this.moneyDtoMapper = moneyDtoMapper;
    }

    @PostMapping("/api/v1/portfolios")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PortfolioDto> createPortfolio(@Valid @RequestBody CreatePortfolioRequest request) {
        Portfolio portfolio = portfolioService.createPortfolio(request.userId(), request.name());
        return ApiResponse.success(portfolioDtoMapper.toDto(portfolio), "Portfolio created successfully.");
    }

    @GetMapping("/api/v1/portfolios")
    public ApiResponse<List<PortfolioDto>> listPortfolios(@RequestParam Long userId) {
        List<PortfolioDto> portfolios =
                portfolioService.listPortfolios(userId).stream().map(portfolioDtoMapper::toDto).toList();
        return ApiResponse.success(portfolios, "Portfolios retrieved successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/holdings")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<HoldingDto> addHolding(
            @PathVariable Long portfolioId, @Valid @RequestBody AddHoldingRequest request) {
        Holding holding = portfolioService.addHolding(
                portfolioId,
                request.securityId(),
                request.quantity(),
                moneyDtoMapper.toDomain(request.averagePrice()),
                moneyDtoMapper.toDomain(request.lastPrice()));
        return ApiResponse.success(holdingDtoMapper.toDto(holding), "Holding added successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/positions")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PositionDto> addPosition(
            @PathVariable Long portfolioId, @Valid @RequestBody AddPositionRequest request) {
        Position position = portfolioService.addPosition(
                portfolioId,
                request.securityId(),
                request.positionType(),
                request.quantity(),
                moneyDtoMapper.toDomain(request.averagePrice()),
                moneyDtoMapper.toDomain(request.lastPrice()));
        return ApiResponse.success(positionDtoMapper.toDto(position), "Position added successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/holdings")
    public ApiResponse<List<HoldingDto>> listHoldings(@PathVariable Long portfolioId) {
        List<HoldingDto> holdings =
                portfolioService.listHoldings(portfolioId).stream().map(holdingDtoMapper::toDto).toList();
        return ApiResponse.success(holdings, "Holdings retrieved successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/positions")
    public ApiResponse<List<PositionDto>> listPositions(@PathVariable Long portfolioId) {
        List<PositionDto> positions =
                portfolioService.listPositions(portfolioId).stream().map(positionDtoMapper::toDto).toList();
        return ApiResponse.success(positions, "Positions retrieved successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/value")
    public ApiResponse<Map<String, BigDecimal>> calculateValue(@PathVariable Long portfolioId) {
        Map<String, BigDecimal> value = calculatePortfolioValueUseCase.calculatePortfolioValue(portfolioId);
        return ApiResponse.success(value, "Portfolio value calculated successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/gain-loss")
    public ApiResponse<List<HoldingGainLossDto>> calculateGainLoss(@PathVariable Long portfolioId) {
        List<HoldingGainLossDto> gainLoss = calculateGainLossUseCase.calculateGainLoss(portfolioId).stream()
                .map(holdingGainLossDtoMapper::toDto)
                .toList();
        return ApiResponse.success(gainLoss, "Gain/loss calculated successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/holdings/sync")
    public ApiResponse<List<HoldingDto>> syncHoldings(
            @PathVariable Long portfolioId, @Valid @RequestBody SyncHoldingsRequest request) {
        List<HoldingDto> holdings = syncHoldingsUseCase.syncHoldings(portfolioId, request.brokerAccountId()).stream()
                .map(holdingDtoMapper::toDto)
                .toList();
        return ApiResponse.success(holdings, "Holdings synced successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/positions/sync")
    public ApiResponse<List<PositionDto>> syncPositions(
            @PathVariable Long portfolioId, @Valid @RequestBody SyncPositionsRequest request) {
        List<PositionDto> positions = syncPositionsUseCase.syncPositions(portfolioId, request.brokerAccountId())
                .stream()
                .map(positionDtoMapper::toDto)
                .toList();
        return ApiResponse.success(positions, "Positions synced successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/sync")
    public ApiResponse<PortfolioSyncResponseDto> syncPortfolio(
            @PathVariable Long portfolioId, @Valid @RequestBody SyncPortfolioRequest request) {
        SyncPortfolioUseCase.PortfolioSyncResult result =
                syncPortfolioUseCase.syncPortfolio(portfolioId, request.brokerAccountId());
        PortfolioSyncResponseDto response = new PortfolioSyncResponseDto(
                result.holdings().stream().map(holdingDtoMapper::toDto).toList(),
                result.positions().stream().map(positionDtoMapper::toDto).toList(),
                result.orders().stream().map(orderDtoMapper::toDto).toList(),
                result.trades().stream().map(tradeDtoMapper::toDto).toList());
        return ApiResponse.success(response, "Portfolio synced successfully.");
    }
}
