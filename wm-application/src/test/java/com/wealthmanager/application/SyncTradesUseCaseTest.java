package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerTrade;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.OrderRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.TradeRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SyncTradesUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");
    private static final Instant TRADED_AT = Instant.parse("2026-01-15T04:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    @Mock
    private TradeRepositoryPort tradeRepositoryPort;

    @Mock
    private OrderRepositoryPort orderRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private BrokerPort brokerPort;

    private SyncTradesUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new SyncTradesUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                tradeRepositoryPort,
                orderRepositoryPort,
                securityRepositoryPort,
                brokerPort,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.syncTrades(10L, 20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerAccountRepositoryPort, brokerPort, tradeRepositoryPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotConnected() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount notConnected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(notConnected));

        assertThatThrownBy(() -> useCase.syncTrades(10L, 20L)).isInstanceOf(ConflictException.class);

        verifyNoInteractions(brokerPort, tradeRepositoryPort);
    }

    @Test
    void shouldSkipTradeWhenSecurityUnknown() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money price = new Money(new BigDecimal("100"), "INR");
        BrokerTrade brokerTrade = new BrokerTrade(
                "trade-1", "order-1", "UNKNOWN", Exchange.NSE, TransactionType.BUY, new BigDecimal("5"), price,
                TRADED_AT);
        when(brokerPort.fetchTrades("access-token")).thenReturn(List.of(brokerTrade));
        when(securityRepositoryPort.findByExchangeAndSymbol(Exchange.NSE, "UNKNOWN")).thenReturn(Optional.empty());

        List<Trade> result = useCase.syncTrades(10L, 20L);

        assertThat(result).isEmpty();
        verify(tradeRepositoryPort, never()).save(any());
    }

    @Test
    void shouldCreateNewTradeAndResolveOrderIdWhenOrderKnown() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money price = new Money(new BigDecimal("1500.5"), "INR");
        BrokerTrade brokerTrade = new BrokerTrade(
                "trade-1", "order-1", "INFY", Exchange.NSE, TransactionType.BUY, new BigDecimal("10"), price,
                TRADED_AT);
        when(brokerPort.fetchTrades("access-token")).thenReturn(List.of(brokerTrade));

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
        when(securityRepositoryPort.findByExchangeAndSymbol(Exchange.NSE, "INFY")).thenReturn(Optional.of(security));

        Order knownOrder = new Order(
                50L, 10L, 30L, "order-1", TransactionType.BUY, OrderType.LIMIT, new BigDecimal("10"), price,
                OrderStatus.COMPLETE, TRADED_AT, NOW, NOW);
        when(orderRepositoryPort.findByBrokerOrderId("order-1")).thenReturn(Optional.of(knownOrder));
        when(tradeRepositoryPort.findByBrokerTradeId("trade-1")).thenReturn(Optional.empty());

        Trade saved = new Trade(
                60L, 50L, 10L, 30L, "trade-1", TransactionType.BUY, new BigDecimal("10"), price, TRADED_AT, NOW, NOW);
        when(tradeRepositoryPort.save(any())).thenReturn(saved);

        List<Trade> result = useCase.syncTrades(10L, 20L);

        assertThat(result).containsExactly(saved);
    }

    @Test
    void shouldCreateNewTradeWithNullOrderIdWhenOrderUnknown() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money price = new Money(new BigDecimal("1500.5"), "INR");
        BrokerTrade brokerTrade = new BrokerTrade(
                "trade-1", "unknown-order", "INFY", Exchange.NSE, TransactionType.BUY, new BigDecimal("10"), price,
                TRADED_AT);
        when(brokerPort.fetchTrades("access-token")).thenReturn(List.of(brokerTrade));

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
        when(securityRepositoryPort.findByExchangeAndSymbol(Exchange.NSE, "INFY")).thenReturn(Optional.of(security));
        when(orderRepositoryPort.findByBrokerOrderId("unknown-order")).thenReturn(Optional.empty());
        when(tradeRepositoryPort.findByBrokerTradeId("trade-1")).thenReturn(Optional.empty());

        Trade saved = new Trade(
                60L, null, 10L, 30L, "trade-1", TransactionType.BUY, new BigDecimal("10"), price, TRADED_AT, NOW, NOW);
        when(tradeRepositoryPort.save(any())).thenReturn(saved);

        List<Trade> result = useCase.syncTrades(10L, 20L);

        assertThat(result).containsExactly(saved);
    }
}
