package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.CapitalGain;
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
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalculateCapitalGainsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");
    private static final Instant DAY1 = Instant.parse("2025-01-01T09:00:00Z");
    private static final Instant DAY2 = Instant.parse("2025-06-01T09:00:00Z");
    private static final Instant DAY3 = Instant.parse("2025-12-01T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private TradeRepositoryPort tradeRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    private CalculateCapitalGainsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculateCapitalGainsUseCase(portfolioRepositoryPort, tradeRepositoryPort, securityRepositoryPort);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.calculateCapitalGains(99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnEmptyWhenOnlyBuyTrades() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(trade(30L, TransactionType.BUY, "10", "100", DAY1)));
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security(30L)));

        assertThat(useCase.calculateCapitalGains(10L)).isEmpty();
    }

    @Test
    void shouldCalculateSimpleFifoMatch() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(
                trade(30L, TransactionType.BUY, "10", "100", DAY1),
                trade(30L, TransactionType.SELL, "10", "150", DAY2)));
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security(30L)));

        List<CapitalGain> result = useCase.calculateCapitalGains(10L);

        assertThat(result).hasSize(1);
        CapitalGain gain = result.get(0);
        assertThat(gain.proceeds().amount()).isEqualByComparingTo("1500");
        assertThat(gain.costBasis().amount()).isEqualByComparingTo("1000");
        assertThat(gain.realizedGain().amount()).isEqualByComparingTo("500");
    }

    @Test
    void shouldMatchAcrossMultipleLotsFifo() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(
                trade(30L, TransactionType.BUY, "5", "100", DAY1),
                trade(30L, TransactionType.BUY, "5", "120", DAY2),
                trade(30L, TransactionType.SELL, "8", "150", DAY3)));
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security(30L)));

        List<CapitalGain> result = useCase.calculateCapitalGains(10L);

        assertThat(result).hasSize(1);
        CapitalGain gain = result.get(0);
        // FIFO: 5 @ 100 + 3 @ 120 = 500 + 360 = 860 cost basis
        assertThat(gain.costBasis().amount()).isEqualByComparingTo("860");
        assertThat(gain.proceeds().amount()).isEqualByComparingTo("1200");
        assertThat(gain.realizedGain().amount()).isEqualByComparingTo("340");
    }

    @Test
    void shouldTreatUnmatchedSellQuantityAsZeroCostBasis() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(tradeRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(
                trade(30L, TransactionType.SELL, "10", "150", DAY1)));
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security(30L)));

        List<CapitalGain> result = useCase.calculateCapitalGains(10L);

        assertThat(result).hasSize(1);
        CapitalGain gain = result.get(0);
        assertThat(gain.costBasis().amount()).isEqualByComparingTo("0");
        assertThat(gain.realizedGain().amount()).isEqualByComparingTo("1500");
    }

    private static Trade trade(Long securityId, TransactionType type, String quantity, String price, Instant tradedAt) {
        Money money = new Money(new BigDecimal(price), "USD");
        return new Trade(
                1L, null, 10L, securityId, "trade-" + tradedAt, type, new BigDecimal(quantity), money, tradedAt, NOW, NOW);
    }

    private static Security security(Long id) {
        return new Security(id, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
    }
}
