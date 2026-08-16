package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PortfolioSummary;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.domain.XirrResult;
import com.wealthmanager.ports.TradeRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalculateXirrUseCaseTest {

    private static final Instant TRADE_DATE = Instant.parse("2025-01-15T00:00:00Z");
    private static final Instant NOW = Instant.parse("2026-01-15T00:00:00Z");

    @Mock
    private GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;

    @Mock
    private TradeRepositoryPort tradeRepositoryPort;

    private CalculateXirrUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculateXirrUseCase(
                getPortfolioSummaryUseCase, tradeRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        assertThatThrownBy(() -> useCase.calculateXirr(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowWhenPortfolioHasMultipleCurrencies() {
        CurrencySummary usd = currencySummary("USD", "1100");
        CurrencySummary inr = currencySummary("INR", "50000");
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenReturn(new PortfolioSummary(10L, 2, List.of(usd, inr)));

        assertThatThrownBy(() -> useCase.calculateXirr(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldThrowWhenNoTrades() {
        when(getPortfolioSummaryUseCase.getSummary(10L))
                .thenReturn(new PortfolioSummary(10L, 1, List.of(currencySummary("USD", "1100"))));
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());

        assertThatThrownBy(() -> useCase.calculateXirr(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldThrowWhenTradeCurrencyDiffersFromPortfolioCurrency() {
        when(getPortfolioSummaryUseCase.getSummary(10L))
                .thenReturn(new PortfolioSummary(10L, 1, List.of(currencySummary("USD", "1100"))));
        Trade inrTrade = new Trade(
                1L, null, 10L, 30L, "trade-1", TransactionType.BUY, BigDecimal.TEN, new Money(new BigDecimal("100"), "INR"),
                TRADE_DATE, TRADE_DATE, TRADE_DATE);
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(inrTrade));

        assertThatThrownBy(() -> useCase.calculateXirr(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldCalculateXirrForSingleBuyTradeHeldOneYear() {
        when(getPortfolioSummaryUseCase.getSummary(10L))
                .thenReturn(new PortfolioSummary(10L, 1, List.of(currencySummary("USD", "1100"))));
        Trade buyTrade = new Trade(
                1L, null, 10L, 30L, "trade-1", TransactionType.BUY, BigDecimal.TEN, new Money(new BigDecimal("100"), "USD"),
                TRADE_DATE, TRADE_DATE, TRADE_DATE);
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(buyTrade));

        XirrResult result = useCase.calculateXirr(10L);

        assertThat(result.portfolioId()).isEqualTo(10L);
        assertThat(result.currentValue().amount()).isEqualByComparingTo("1100");
        assertThat(result.xirrPercent()).isCloseTo(new BigDecimal("10.00"), Offset.offset(new BigDecimal("0.05")));
    }

    private static CurrencySummary currencySummary(String currency, String marketValue) {
        BigDecimal value = new BigDecimal(marketValue);
        return new CurrencySummary(currency, value, value, BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
