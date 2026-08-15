package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.Position;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SyncPortfolioUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private SyncHoldingsUseCase syncHoldingsUseCase;

    @Mock
    private SyncPositionsUseCase syncPositionsUseCase;

    @Mock
    private SyncOrdersUseCase syncOrdersUseCase;

    @Mock
    private SyncTradesUseCase syncTradesUseCase;

    private SyncPortfolioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new SyncPortfolioUseCase(
                syncHoldingsUseCase, syncPositionsUseCase, syncOrdersUseCase, syncTradesUseCase);
    }

    @Test
    void shouldSyncHoldingsPositionsOrdersAndTrades() {
        Money price = new Money(new BigDecimal("1500.5"), "INR");

        List<Holding> holdings = List.of(new Holding(1L, 10L, 30L, BigDecimal.TEN, price, price, NOW, NOW));
        List<Position> positions = List.of(
                new Position(2L, 10L, 30L, PositionType.NET, BigDecimal.TEN, price, price, NOW, NOW));
        List<Order> orders = List.of(new Order(
                3L, 10L, 30L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.TEN, price,
                OrderStatus.COMPLETE, NOW, NOW, NOW));
        List<Trade> trades = List.of(new Trade(
                4L, 3L, 10L, 30L, "trade-1", TransactionType.BUY, BigDecimal.TEN, price, NOW, NOW, NOW));

        when(syncHoldingsUseCase.syncHoldings(10L, 20L)).thenReturn(holdings);
        when(syncPositionsUseCase.syncPositions(10L, 20L)).thenReturn(positions);
        when(syncOrdersUseCase.syncOrders(10L, 20L)).thenReturn(orders);
        when(syncTradesUseCase.syncTrades(10L, 20L)).thenReturn(trades);

        SyncPortfolioUseCase.PortfolioSyncResult result = useCase.syncPortfolio(10L, 20L);

        assertThat(result.holdings()).isEqualTo(holdings);
        assertThat(result.positions()).isEqualTo(positions);
        assertThat(result.orders()).isEqualTo(orders);
        assertThat(result.trades()).isEqualTo(trades);
    }
}
