package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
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
class TradeServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private TradeRepositoryPort tradeRepositoryPort;

    private TradeService service;

    @BeforeEach
    void setUp() {
        service = new TradeService(
                portfolioRepositoryPort, securityRepositoryPort, tradeRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldAddTradeWhenPortfolioAndSecurityExist() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L))
                .thenReturn(Optional.of(new Security(20L, "US0000000001", "TCS", Exchange.NSE, "Tata", AssetClass.EQUITY, NOW, NOW)));
        Money price = new Money(new BigDecimal("100"), "USD");
        Trade expected =
                new Trade(30L, null, 10L, 20L, "trade-1", TransactionType.BUY, BigDecimal.TEN, price, NOW, NOW, NOW);
        when(tradeRepositoryPort.save(any())).thenReturn(expected);

        Trade result = service.addTrade(10L, 20L, null, "trade-1", TransactionType.BUY, BigDecimal.TEN, price, NOW);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenAddingTradeToMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());
        Money price = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addTrade(10L, 20L, null, "trade-1", TransactionType.BUY, BigDecimal.ONE, price, NOW))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(securityRepositoryPort, tradeRepositoryPort);
    }

    @Test
    void shouldThrowWhenAddingTradeForMissingSecurity() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L)).thenReturn(Optional.empty());
        Money price = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addTrade(10L, 20L, null, "trade-1", TransactionType.BUY, BigDecimal.ONE, price, NOW))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(tradeRepositoryPort);
    }

    @Test
    void shouldListTradesForPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Money price = new Money(BigDecimal.TEN, "USD");
        List<Trade> trades =
                List.of(new Trade(30L, null, 10L, 20L, "trade-1", TransactionType.BUY, BigDecimal.ONE, price, NOW, NOW, NOW));
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(trades);

        assertThat(service.listTrades(10L)).isEqualTo(trades);
    }

    @Test
    void shouldThrowWhenListingTradesForMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listTrades(10L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(tradeRepositoryPort);
    }
}
