package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.AddHoldingRequest;
import com.wealthmanager.adapter.rest.dto.AddPositionRequest;
import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.AssetClassAllocationDto;
import com.wealthmanager.adapter.rest.dto.BrokerQuoteDto;
import com.wealthmanager.adapter.rest.dto.CagrResultDto;
import com.wealthmanager.adapter.rest.dto.CapitalGainDto;
import com.wealthmanager.adapter.rest.dto.CreatePortfolioRequest;
import com.wealthmanager.adapter.rest.dto.HoldingDto;
import com.wealthmanager.adapter.rest.dto.HoldingGainLossDto;
import com.wealthmanager.adapter.rest.dto.PortfolioDto;
import com.wealthmanager.adapter.rest.dto.PortfolioSnapshotDto;
import com.wealthmanager.adapter.rest.dto.PortfolioSummaryDto;
import com.wealthmanager.adapter.rest.dto.PortfolioSyncResponseDto;
import com.wealthmanager.adapter.rest.dto.PositionDto;
import com.wealthmanager.adapter.rest.dto.XirrResultDto;
import com.wealthmanager.adapter.rest.mapper.AssetClassAllocationDtoMapper;
import com.wealthmanager.adapter.rest.mapper.BrokerQuoteDtoMapper;
import com.wealthmanager.adapter.rest.mapper.CagrResultDtoMapper;
import com.wealthmanager.adapter.rest.mapper.CapitalGainDtoMapper;
import com.wealthmanager.adapter.rest.mapper.HoldingDtoMapper;
import com.wealthmanager.adapter.rest.mapper.HoldingGainLossDtoMapper;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapper;
import com.wealthmanager.adapter.rest.mapper.OrderDtoMapper;
import com.wealthmanager.adapter.rest.mapper.PortfolioDtoMapper;
import com.wealthmanager.adapter.rest.mapper.PortfolioSnapshotDtoMapper;
import com.wealthmanager.adapter.rest.mapper.PortfolioSummaryDtoMapper;
import com.wealthmanager.adapter.rest.mapper.PositionDtoMapper;
import com.wealthmanager.adapter.rest.mapper.TradeDtoMapper;
import com.wealthmanager.adapter.rest.mapper.XirrResultDtoMapper;
import com.wealthmanager.adapter.rest.dto.SyncHoldingsRequest;
import com.wealthmanager.adapter.rest.dto.SyncPortfolioRequest;
import com.wealthmanager.adapter.rest.dto.SyncPositionsRequest;
import com.wealthmanager.application.CalculateAssetAllocationUseCase;
import com.wealthmanager.application.CalculateCagrUseCase;
import com.wealthmanager.application.CalculateCapitalGainsUseCase;
import com.wealthmanager.application.CalculateGainLossUseCase;
import com.wealthmanager.application.CalculatePortfolioValueUseCase;
import com.wealthmanager.application.CalculateXirrUseCase;
import com.wealthmanager.application.GetPortfolioLiveQuotesUseCase;
import com.wealthmanager.application.GetPortfolioSnapshotsUseCase;
import com.wealthmanager.application.GetPortfolioSummaryUseCase;
import com.wealthmanager.application.PortfolioService;
import com.wealthmanager.application.RecordPortfolioSnapshotUseCase;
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
    private final GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;
    private final RecordPortfolioSnapshotUseCase recordPortfolioSnapshotUseCase;
    private final GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase;
    private final CalculateCagrUseCase calculateCagrUseCase;
    private final CalculateXirrUseCase calculateXirrUseCase;
    private final CalculateAssetAllocationUseCase calculateAssetAllocationUseCase;
    private final CalculateCapitalGainsUseCase calculateCapitalGainsUseCase;
    private final SyncHoldingsUseCase syncHoldingsUseCase;
    private final SyncPositionsUseCase syncPositionsUseCase;
    private final SyncPortfolioUseCase syncPortfolioUseCase;
    private final GetPortfolioLiveQuotesUseCase getPortfolioLiveQuotesUseCase;
    private final PortfolioDtoMapper portfolioDtoMapper;
    private final HoldingDtoMapper holdingDtoMapper;
    private final HoldingGainLossDtoMapper holdingGainLossDtoMapper;
    private final PortfolioSummaryDtoMapper portfolioSummaryDtoMapper;
    private final PortfolioSnapshotDtoMapper portfolioSnapshotDtoMapper;
    private final CagrResultDtoMapper cagrResultDtoMapper;
    private final XirrResultDtoMapper xirrResultDtoMapper;
    private final AssetClassAllocationDtoMapper assetClassAllocationDtoMapper;
    private final CapitalGainDtoMapper capitalGainDtoMapper;
    private final PositionDtoMapper positionDtoMapper;
    private final OrderDtoMapper orderDtoMapper;
    private final TradeDtoMapper tradeDtoMapper;
    private final MoneyDtoMapper moneyDtoMapper;
    private final BrokerQuoteDtoMapper brokerQuoteDtoMapper;

    public PortfolioController(
            PortfolioService portfolioService,
            CalculatePortfolioValueUseCase calculatePortfolioValueUseCase,
            CalculateGainLossUseCase calculateGainLossUseCase,
            GetPortfolioSummaryUseCase getPortfolioSummaryUseCase,
            RecordPortfolioSnapshotUseCase recordPortfolioSnapshotUseCase,
            GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase,
            CalculateCagrUseCase calculateCagrUseCase,
            CalculateXirrUseCase calculateXirrUseCase,
            CalculateAssetAllocationUseCase calculateAssetAllocationUseCase,
            CalculateCapitalGainsUseCase calculateCapitalGainsUseCase,
            SyncHoldingsUseCase syncHoldingsUseCase,
            SyncPositionsUseCase syncPositionsUseCase,
            SyncPortfolioUseCase syncPortfolioUseCase,
            GetPortfolioLiveQuotesUseCase getPortfolioLiveQuotesUseCase,
            PortfolioDtoMapper portfolioDtoMapper,
            HoldingDtoMapper holdingDtoMapper,
            HoldingGainLossDtoMapper holdingGainLossDtoMapper,
            PortfolioSummaryDtoMapper portfolioSummaryDtoMapper,
            PortfolioSnapshotDtoMapper portfolioSnapshotDtoMapper,
            CagrResultDtoMapper cagrResultDtoMapper,
            XirrResultDtoMapper xirrResultDtoMapper,
            AssetClassAllocationDtoMapper assetClassAllocationDtoMapper,
            CapitalGainDtoMapper capitalGainDtoMapper,
            PositionDtoMapper positionDtoMapper,
            OrderDtoMapper orderDtoMapper,
            TradeDtoMapper tradeDtoMapper,
            MoneyDtoMapper moneyDtoMapper,
            BrokerQuoteDtoMapper brokerQuoteDtoMapper) {
        this.portfolioService = portfolioService;
        this.calculatePortfolioValueUseCase = calculatePortfolioValueUseCase;
        this.calculateGainLossUseCase = calculateGainLossUseCase;
        this.getPortfolioSummaryUseCase = getPortfolioSummaryUseCase;
        this.recordPortfolioSnapshotUseCase = recordPortfolioSnapshotUseCase;
        this.getPortfolioSnapshotsUseCase = getPortfolioSnapshotsUseCase;
        this.calculateCagrUseCase = calculateCagrUseCase;
        this.calculateXirrUseCase = calculateXirrUseCase;
        this.calculateAssetAllocationUseCase = calculateAssetAllocationUseCase;
        this.calculateCapitalGainsUseCase = calculateCapitalGainsUseCase;
        this.syncHoldingsUseCase = syncHoldingsUseCase;
        this.syncPositionsUseCase = syncPositionsUseCase;
        this.syncPortfolioUseCase = syncPortfolioUseCase;
        this.getPortfolioLiveQuotesUseCase = getPortfolioLiveQuotesUseCase;
        this.portfolioDtoMapper = portfolioDtoMapper;
        this.holdingDtoMapper = holdingDtoMapper;
        this.holdingGainLossDtoMapper = holdingGainLossDtoMapper;
        this.portfolioSummaryDtoMapper = portfolioSummaryDtoMapper;
        this.portfolioSnapshotDtoMapper = portfolioSnapshotDtoMapper;
        this.cagrResultDtoMapper = cagrResultDtoMapper;
        this.xirrResultDtoMapper = xirrResultDtoMapper;
        this.assetClassAllocationDtoMapper = assetClassAllocationDtoMapper;
        this.capitalGainDtoMapper = capitalGainDtoMapper;
        this.positionDtoMapper = positionDtoMapper;
        this.orderDtoMapper = orderDtoMapper;
        this.tradeDtoMapper = tradeDtoMapper;
        this.moneyDtoMapper = moneyDtoMapper;
        this.brokerQuoteDtoMapper = brokerQuoteDtoMapper;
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

    @GetMapping("/api/v1/portfolios/{portfolioId}/summary")
    public ApiResponse<PortfolioSummaryDto> getSummary(@PathVariable Long portfolioId) {
        PortfolioSummaryDto summary = portfolioSummaryDtoMapper.toDto(getPortfolioSummaryUseCase.getSummary(portfolioId));
        return ApiResponse.success(summary, "Portfolio summary retrieved successfully.");
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/snapshots")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PortfolioSnapshotDto> recordSnapshot(@PathVariable Long portfolioId) {
        PortfolioSnapshotDto snapshot =
                portfolioSnapshotDtoMapper.toDto(recordPortfolioSnapshotUseCase.recordSnapshot(portfolioId));
        return ApiResponse.success(snapshot, "Portfolio snapshot recorded successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/snapshots")
    public ApiResponse<List<PortfolioSnapshotDto>> listSnapshots(@PathVariable Long portfolioId) {
        List<PortfolioSnapshotDto> snapshots = getPortfolioSnapshotsUseCase.getSnapshots(portfolioId).stream()
                .map(portfolioSnapshotDtoMapper::toDto)
                .toList();
        return ApiResponse.success(snapshots, "Portfolio snapshots retrieved successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/cagr")
    public ApiResponse<CagrResultDto> calculateCagr(@PathVariable Long portfolioId) {
        CagrResultDto result = cagrResultDtoMapper.toDto(calculateCagrUseCase.calculateCagr(portfolioId));
        return ApiResponse.success(result, "CAGR calculated successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/xirr")
    public ApiResponse<XirrResultDto> calculateXirr(@PathVariable Long portfolioId) {
        XirrResultDto result = xirrResultDtoMapper.toDto(calculateXirrUseCase.calculateXirr(portfolioId));
        return ApiResponse.success(result, "XIRR calculated successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/asset-allocation")
    public ApiResponse<List<AssetClassAllocationDto>> calculateAssetAllocation(@PathVariable Long portfolioId) {
        List<AssetClassAllocationDto> allocation = calculateAssetAllocationUseCase
                .calculateAssetAllocation(portfolioId).stream()
                .map(assetClassAllocationDtoMapper::toDto)
                .toList();
        return ApiResponse.success(allocation, "Asset allocation calculated successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/capital-gains")
    public ApiResponse<List<CapitalGainDto>> calculateCapitalGains(@PathVariable Long portfolioId) {
        List<CapitalGainDto> capitalGains = calculateCapitalGainsUseCase.calculateCapitalGains(portfolioId).stream()
                .map(capitalGainDtoMapper::toDto)
                .toList();
        return ApiResponse.success(capitalGains, "Capital gains calculated successfully.");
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

    @GetMapping("/api/v1/portfolios/{portfolioId}/quotes")
    public ApiResponse<List<BrokerQuoteDto>> getLiveQuotes(
            @PathVariable Long portfolioId, @RequestParam Long brokerAccountId) {
        List<BrokerQuoteDto> quotes = getPortfolioLiveQuotesUseCase.getLiveQuotes(portfolioId, brokerAccountId).stream()
                .map(brokerQuoteDtoMapper::toDto)
                .toList();
        return ApiResponse.success(quotes, "Live quotes retrieved successfully.");
    }
}
