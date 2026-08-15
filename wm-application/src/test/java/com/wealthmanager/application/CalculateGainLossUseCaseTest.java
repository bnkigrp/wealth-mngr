package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.HoldingGainLoss;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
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
class CalculateGainLossUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private HoldingRepositoryPort holdingRepositoryPort;

    private CalculateGainLossUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculateGainLossUseCase(portfolioRepositoryPort, holdingRepositoryPort);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.calculateGainLoss(99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnEmptyListForPortfolioWithNoHoldings() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());

        assertThat(useCase.calculateGainLoss(10L)).isEmpty();
    }

    @Test
    void shouldCalculateGainWhenLastPriceAboveAveragePrice() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Holding holding = new Holding(
                20L, 10L, 30L, new BigDecimal("10"),
                new Money(new BigDecimal("100"), "USD"), new Money(new BigDecimal("150"), "USD"), NOW, NOW);
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(holding));

        List<HoldingGainLoss> result = useCase.calculateGainLoss(10L);

        assertThat(result).hasSize(1);
        HoldingGainLoss gainLoss = result.get(0);
        assertThat(gainLoss.securityId()).isEqualTo(30L);
        assertThat(gainLoss.costBasis().amount()).isEqualByComparingTo("1000");
        assertThat(gainLoss.marketValue().amount()).isEqualByComparingTo("1500");
        assertThat(gainLoss.gainLoss().amount()).isEqualByComparingTo("500");
        assertThat(gainLoss.gainLoss().currency()).isEqualTo("USD");
        assertThat(gainLoss.gainLossPercent()).isEqualByComparingTo("50.00");
    }

    @Test
    void shouldCalculateLossWhenLastPriceBelowAveragePrice() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Holding holding = new Holding(
                20L, 10L, 30L, new BigDecimal("10"),
                new Money(new BigDecimal("100"), "USD"), new Money(new BigDecimal("80"), "USD"), NOW, NOW);
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(holding));

        List<HoldingGainLoss> result = useCase.calculateGainLoss(10L);

        HoldingGainLoss gainLoss = result.get(0);
        assertThat(gainLoss.gainLoss().amount()).isEqualByComparingTo("-200");
        assertThat(gainLoss.gainLossPercent()).isEqualByComparingTo("-20.00");
    }

    @Test
    void shouldReturnZeroPercentWhenCostBasisIsZero() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Holding holding = new Holding(
                20L, 10L, 30L, new BigDecimal("10"),
                new Money(BigDecimal.ZERO, "USD"), new Money(new BigDecimal("80"), "USD"), NOW, NOW);
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(holding));

        List<HoldingGainLoss> result = useCase.calculateGainLoss(10L);

        assertThat(result.get(0).gainLossPercent()).isEqualByComparingTo("0");
    }
}
