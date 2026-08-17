package com.wealthmanager.adapter.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.AssetClassAllocationDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.BrokerQuoteDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.CagrResultDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.CapitalGainDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.HoldingDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.HoldingGainLossDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.OrderDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.PortfolioDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.PortfolioSnapshotDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.PortfolioSummaryDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.PositionDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.TradeDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.XirrResultDtoMapperImpl;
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
import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.AssetClassAllocation;
import com.wealthmanager.domain.BrokerQuote;
import com.wealthmanager.domain.CagrResult;
import com.wealthmanager.domain.CapitalGain;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.HoldingGainLoss;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.domain.PortfolioSummary;
import com.wealthmanager.domain.Position;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.domain.XirrResult;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PortfolioController.class)
@Import({
    GlobalExceptionHandler.class,
    PortfolioDtoMapperImpl.class,
    HoldingDtoMapperImpl.class,
    HoldingGainLossDtoMapperImpl.class,
    PortfolioSummaryDtoMapperImpl.class,
    PortfolioSnapshotDtoMapperImpl.class,
    CagrResultDtoMapperImpl.class,
    XirrResultDtoMapperImpl.class,
    AssetClassAllocationDtoMapperImpl.class,
    CapitalGainDtoMapperImpl.class,
    PositionDtoMapperImpl.class,
    OrderDtoMapperImpl.class,
    TradeDtoMapperImpl.class,
    MoneyDtoMapperImpl.class,
    BrokerQuoteDtoMapperImpl.class
})
class PortfolioControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PortfolioService portfolioService;

    @MockitoBean
    private CalculatePortfolioValueUseCase calculatePortfolioValueUseCase;

    @MockitoBean
    private CalculateGainLossUseCase calculateGainLossUseCase;

    @MockitoBean
    private GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;

    @MockitoBean
    private RecordPortfolioSnapshotUseCase recordPortfolioSnapshotUseCase;

    @MockitoBean
    private GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase;

    @MockitoBean
    private CalculateCagrUseCase calculateCagrUseCase;

    @MockitoBean
    private CalculateXirrUseCase calculateXirrUseCase;

    @MockitoBean
    private CalculateAssetAllocationUseCase calculateAssetAllocationUseCase;

    @MockitoBean
    private CalculateCapitalGainsUseCase calculateCapitalGainsUseCase;

    @MockitoBean
    private SyncHoldingsUseCase syncHoldingsUseCase;

    @MockitoBean
    private SyncPositionsUseCase syncPositionsUseCase;

    @MockitoBean
    private SyncPortfolioUseCase syncPortfolioUseCase;

    @MockitoBean
    private GetPortfolioLiveQuotesUseCase getPortfolioLiveQuotesUseCase;

    @Test
    void shouldCreatePortfolio() throws Exception {
        Portfolio saved = new Portfolio(10L, 1L, "Retirement", NOW, NOW);
        when(portfolioService.createPortfolio(1L, "Retirement")).thenReturn(saved);

        mockMvc.perform(post("/api/v1/portfolios")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"name\":\"Retirement\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.name").value("Retirement"));
    }

    @Test
    void shouldRejectCreatePortfolioWithBlankName() throws Exception {
        mockMvc.perform(post("/api/v1/portfolios")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"name\":\"\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldReturnNotFoundWhenUserMissing() throws Exception {
        when(portfolioService.createPortfolio(anyLong(), eq("Retirement")))
                .thenThrow(new NotFoundException("User not found: 1"));

        mockMvc.perform(post("/api/v1/portfolios")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"name\":\"Retirement\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldListPortfolios() throws Exception {
        when(portfolioService.listPortfolios(1L)).thenReturn(List.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        mockMvc.perform(get("/api/v1/portfolios").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name").value("Retirement"));
    }

    @Test
    void shouldAddHolding() throws Exception {
        Money price = new Money(new BigDecimal("100"), "USD");
        when(portfolioService.addHolding(eq(10L), eq(20L), any(), any(), any()))
                .thenReturn(new Holding(30L, 10L, 20L, BigDecimal.TEN, price, price, NOW, NOW));

        mockMvc.perform(post("/api/v1/portfolios/10/holdings")
                        .contentType("application/json")
                        .content(
                                "{\"securityId\":20,\"quantity\":10,\"averagePrice\":{\"amount\":100,\"currency\":\"USD\"},"
                                        + "\"lastPrice\":{\"amount\":100,\"currency\":\"USD\"}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(30))
                .andExpect(jsonPath("$.data.averagePrice.currency").value("USD"));
    }

    @Test
    void shouldListHoldings() throws Exception {
        Money price = new Money(new BigDecimal("100"), "USD");
        when(portfolioService.listHoldings(10L))
                .thenReturn(List.of(new Holding(30L, 10L, 20L, BigDecimal.TEN, price, price, NOW, NOW)));

        mockMvc.perform(get("/api/v1/portfolios/10/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value(30));
    }

    @Test
    void shouldListPositions() throws Exception {
        Money price = new Money(new BigDecimal("100"), "USD");
        when(portfolioService.listPositions(10L))
                .thenReturn(List.of(new Position(40L, 10L, 20L, PositionType.NET, BigDecimal.TEN, price, price, NOW, NOW)));

        mockMvc.perform(get("/api/v1/portfolios/10/positions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].positionType").value("NET"));
    }

    @Test
    void shouldReturnNotFoundWhenListingHoldingsForMissingPortfolio() throws Exception {
        when(portfolioService.listHoldings(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/holdings"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldCalculatePortfolioValue() throws Exception {
        when(calculatePortfolioValueUseCase.calculatePortfolioValue(10L))
                .thenReturn(Map.of("USD", new BigDecimal("1250"), "INR", new BigDecimal("50000")));

        mockMvc.perform(get("/api/v1/portfolios/10/value"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.USD").value(1250))
                .andExpect(jsonPath("$.data.INR").value(50000));
    }

    @Test
    void shouldReturnNotFoundWhenCalculatingValueForMissingPortfolio() throws Exception {
        when(calculatePortfolioValueUseCase.calculatePortfolioValue(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/value"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldCalculateGainLoss() throws Exception {
        HoldingGainLoss gainLoss = new HoldingGainLoss(
                30L,
                new BigDecimal("10"),
                new Money(new BigDecimal("100"), "USD"),
                new Money(new BigDecimal("150"), "USD"),
                new Money(new BigDecimal("1000"), "USD"),
                new Money(new BigDecimal("1500"), "USD"),
                new Money(new BigDecimal("500"), "USD"),
                new BigDecimal("50.00"));
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenReturn(List.of(gainLoss));

        mockMvc.perform(get("/api/v1/portfolios/10/gain-loss"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].securityId").value(30))
                .andExpect(jsonPath("$.data[0].gainLoss.amount").value(500))
                .andExpect(jsonPath("$.data[0].gainLossPercent").value(50.00));
    }

    @Test
    void shouldReturnNotFoundWhenCalculatingGainLossForMissingPortfolio() throws Exception {
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/gain-loss"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldGetPortfolioSummary() throws Exception {
        CurrencySummary usdSummary = new CurrencySummary(
                "USD", new BigDecimal("1500"), new BigDecimal("1000"), new BigDecimal("500"), new BigDecimal("50.00"));
        when(getPortfolioSummaryUseCase.getSummary(10L))
                .thenReturn(new PortfolioSummary(10L, 1, List.of(usdSummary)));

        mockMvc.perform(get("/api/v1/portfolios/10/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.portfolioId").value(10))
                .andExpect(jsonPath("$.data.holdingCount").value(1))
                .andExpect(jsonPath("$.data.currencySummaries", hasSize(1)))
                .andExpect(jsonPath("$.data.currencySummaries[0].currency").value("USD"))
                .andExpect(jsonPath("$.data.currencySummaries[0].gainLoss").value(500));
    }

    @Test
    void shouldReturnNotFoundWhenGettingSummaryForMissingPortfolio() throws Exception {
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/summary"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldRecordSnapshot() throws Exception {
        Money value = new Money(new BigDecimal("1500"), "USD");
        PortfolioSnapshot snapshot = new PortfolioSnapshot(1L, 10L, LocalDate.parse("2026-01-15"), value, value, value, NOW);
        when(recordPortfolioSnapshotUseCase.recordSnapshot(10L)).thenReturn(snapshot);

        mockMvc.perform(post("/api/v1/portfolios/10/snapshots"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.snapshotDate").value("2026-01-15"));
    }

    @Test
    void shouldReturnConflictWhenRecordingSnapshotForMultiCurrencyPortfolio() throws Exception {
        when(recordPortfolioSnapshotUseCase.recordSnapshot(10L))
                .thenThrow(new ConflictException("Cannot record a snapshot for a portfolio with 2 currencies; expected exactly 1"));

        mockMvc.perform(post("/api/v1/portfolios/10/snapshots"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldListSnapshots() throws Exception {
        Money value = new Money(new BigDecimal("1500"), "USD");
        PortfolioSnapshot snapshot = new PortfolioSnapshot(1L, 10L, LocalDate.parse("2026-01-15"), value, value, value, NOW);
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L)).thenReturn(List.of(snapshot));

        mockMvc.perform(get("/api/v1/portfolios/10/snapshots"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].snapshotDate").value("2026-01-15"));
    }

    @Test
    void shouldReturnNotFoundWhenListingSnapshotsForMissingPortfolio() throws Exception {
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/snapshots"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldCalculateCagr() throws Exception {
        Money startValue = new Money(new BigDecimal("1000"), "USD");
        Money endValue = new Money(new BigDecimal("2000"), "USD");
        CagrResult result = new CagrResult(
                10L, LocalDate.parse("2025-01-15"), LocalDate.parse("2026-01-15"), startValue, endValue,
                new BigDecimal("100.09"));
        when(calculateCagrUseCase.calculateCagr(10L)).thenReturn(result);

        mockMvc.perform(get("/api/v1/portfolios/10/cagr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.portfolioId").value(10))
                .andExpect(jsonPath("$.data.cagrPercent").value(100.09));
    }

    @Test
    void shouldReturnConflictWhenCalculatingCagrWithInsufficientSnapshots() throws Exception {
        when(calculateCagrUseCase.calculateCagr(10L))
                .thenThrow(new ConflictException("At least 2 snapshots are required to calculate CAGR; found 1"));

        mockMvc.perform(get("/api/v1/portfolios/10/cagr"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldCalculateXirr() throws Exception {
        Money currentValue = new Money(new BigDecimal("1100"), "USD");
        XirrResult result = new XirrResult(10L, LocalDate.parse("2026-01-15"), currentValue, new BigDecimal("10.00"));
        when(calculateXirrUseCase.calculateXirr(10L)).thenReturn(result);

        mockMvc.perform(get("/api/v1/portfolios/10/xirr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.portfolioId").value(10))
                .andExpect(jsonPath("$.data.xirrPercent").value(10.00));
    }

    @Test
    void shouldReturnConflictWhenCalculatingXirrWithNoTrades() throws Exception {
        when(calculateXirrUseCase.calculateXirr(10L))
                .thenThrow(new ConflictException("At least one trade is required to calculate XIRR"));

        mockMvc.perform(get("/api/v1/portfolios/10/xirr"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldCalculateAssetAllocation() throws Exception {
        AssetClassAllocation allocation = new AssetClassAllocation(
                AssetClass.EQUITY, "USD", new BigDecimal("1000"), new BigDecimal("100.00"));
        when(calculateAssetAllocationUseCase.calculateAssetAllocation(10L)).thenReturn(List.of(allocation));

        mockMvc.perform(get("/api/v1/portfolios/10/asset-allocation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].assetClass").value("EQUITY"))
                .andExpect(jsonPath("$.data[0].percentOfCurrency").value(100.00));
    }

    @Test
    void shouldReturnNotFoundWhenCalculatingAssetAllocationForMissingPortfolio() throws Exception {
        when(calculateAssetAllocationUseCase.calculateAssetAllocation(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/asset-allocation"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldCalculateCapitalGains() throws Exception {
        Money proceeds = new Money(new BigDecimal("1500"), "USD");
        Money costBasis = new Money(new BigDecimal("1000"), "USD");
        Money realizedGain = new Money(new BigDecimal("500"), "USD");
        CapitalGain gain = new CapitalGain(30L, "INFY", "Infosys", BigDecimal.TEN, proceeds, costBasis, realizedGain, NOW);
        when(calculateCapitalGainsUseCase.calculateCapitalGains(10L)).thenReturn(List.of(gain));

        mockMvc.perform(get("/api/v1/portfolios/10/capital-gains"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].symbol").value("INFY"))
                .andExpect(jsonPath("$.data[0].realizedGain.amount").value(500));
    }

    @Test
    void shouldReturnNotFoundWhenCalculatingCapitalGainsForMissingPortfolio() throws Exception {
        when(calculateCapitalGainsUseCase.calculateCapitalGains(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/capital-gains"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldSyncHoldings() throws Exception {
        Money price = new Money(new BigDecimal("1500.5"), "INR");
        when(syncHoldingsUseCase.syncHoldings(10L, 20L))
                .thenReturn(List.of(new Holding(30L, 10L, 20L, BigDecimal.TEN, price, price, NOW, NOW)));

        mockMvc.perform(post("/api/v1/portfolios/10/holdings/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value(30));
    }

    @Test
    void shouldReturnConflictWhenSyncingHoldingsForDisconnectedBrokerAccount() throws Exception {
        when(syncHoldingsUseCase.syncHoldings(10L, 20L))
                .thenThrow(new ConflictException("Broker account is not connected: 20"));

        mockMvc.perform(post("/api/v1/portfolios/10/holdings/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldSyncPositions() throws Exception {
        Money price = new Money(new BigDecimal("1500.5"), "INR");
        when(syncPositionsUseCase.syncPositions(10L, 20L))
                .thenReturn(List.of(new Position(40L, 10L, 30L, PositionType.NET, BigDecimal.TEN, price, price, NOW, NOW)));

        mockMvc.perform(post("/api/v1/portfolios/10/positions/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value(40));
    }

    @Test
    void shouldReturnConflictWhenSyncingPositionsForDisconnectedBrokerAccount() throws Exception {
        when(syncPositionsUseCase.syncPositions(10L, 20L))
                .thenThrow(new ConflictException("Broker account is not connected: 20"));

        mockMvc.perform(post("/api/v1/portfolios/10/positions/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldSyncPortfolio() throws Exception {
        Money price = new Money(new BigDecimal("1500.5"), "INR");
        List<Holding> holdings = List.of(new Holding(30L, 10L, 20L, BigDecimal.TEN, price, price, NOW, NOW));
        List<Position> positions =
                List.of(new Position(40L, 10L, 20L, PositionType.NET, BigDecimal.TEN, price, price, NOW, NOW));
        List<Order> orders = List.of(new Order(
                50L, 10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.TEN, price,
                OrderStatus.COMPLETE, NOW, NOW, NOW));
        List<Trade> trades = List.of(new Trade(
                60L, 50L, 10L, 20L, "trade-1", TransactionType.BUY, BigDecimal.TEN, price, NOW, NOW, NOW));
        when(syncPortfolioUseCase.syncPortfolio(10L, 20L))
                .thenReturn(new SyncPortfolioUseCase.PortfolioSyncResult(holdings, positions, orders, trades));

        mockMvc.perform(post("/api/v1/portfolios/10/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.holdings", hasSize(1)))
                .andExpect(jsonPath("$.data.positions", hasSize(1)))
                .andExpect(jsonPath("$.data.orders", hasSize(1)))
                .andExpect(jsonPath("$.data.trades", hasSize(1)))
                .andExpect(jsonPath("$.data.orders[0].brokerOrderId").value("order-1"))
                .andExpect(jsonPath("$.data.trades[0].brokerTradeId").value("trade-1"));
    }

    @Test
    void shouldReturnConflictWhenSyncingPortfolioForDisconnectedBrokerAccount() throws Exception {
        when(syncPortfolioUseCase.syncPortfolio(10L, 20L))
                .thenThrow(new ConflictException("Broker account is not connected: 20"));

        mockMvc.perform(post("/api/v1/portfolios/10/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldReturnNotFoundWhenSyncingPortfolioForMissingPortfolio() throws Exception {
        when(syncPortfolioUseCase.syncPortfolio(10L, 20L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(post("/api/v1/portfolios/10/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldGetLiveQuotes() throws Exception {
        Money price = new Money(new BigDecimal("1550.75"), "INR");
        BrokerQuote quote = new BrokerQuote("INFY", Exchange.NSE, price, price, NOW);
        when(getPortfolioLiveQuotesUseCase.getLiveQuotes(10L, 20L)).thenReturn(List.of(quote));

        mockMvc.perform(get("/api/v1/portfolios/10/quotes").param("brokerAccountId", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].tradingSymbol").value("INFY"))
                .andExpect(jsonPath("$.data[0].lastPrice.amount").value(1550.75));
    }

    @Test
    void shouldReturnConflictWhenGettingLiveQuotesForDisconnectedBrokerAccount() throws Exception {
        when(getPortfolioLiveQuotesUseCase.getLiveQuotes(10L, 20L))
                .thenThrow(new ConflictException("Broker account is not connected: 20"));

        mockMvc.perform(get("/api/v1/portfolios/10/quotes").param("brokerAccountId", "20"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldReturnNotFoundWhenGettingLiveQuotesForMissingPortfolio() throws Exception {
        when(getPortfolioLiveQuotesUseCase.getLiveQuotes(10L, 20L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/quotes").param("brokerAccountId", "20"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }
}
