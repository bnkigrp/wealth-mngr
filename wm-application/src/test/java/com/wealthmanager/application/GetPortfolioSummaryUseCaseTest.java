package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.HoldingGainLoss;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PortfolioSummary;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetPortfolioSummaryUseCaseTest {

    @Mock
    private CalculateGainLossUseCase calculateGainLossUseCase;

    private GetPortfolioSummaryUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetPortfolioSummaryUseCase(calculateGainLossUseCase);
    }

    @Test
    void shouldReturnZeroHoldingsAndEmptyCurrenciesWhenPortfolioHasNoHoldings() {
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenReturn(List.of());

        PortfolioSummary summary = useCase.getSummary(10L);

        assertThat(summary.portfolioId()).isEqualTo(10L);
        assertThat(summary.holdingCount()).isZero();
        assertThat(summary.currencySummaries()).isEmpty();
    }

    @Test
    void shouldAggregateHoldingsInTheSameCurrency() {
        HoldingGainLoss holdingOne = gainLoss(20L, "1000", "1500", "USD");
        HoldingGainLoss holdingTwo = gainLoss(21L, "500", "400", "USD");
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenReturn(List.of(holdingOne, holdingTwo));

        PortfolioSummary summary = useCase.getSummary(10L);

        assertThat(summary.holdingCount()).isEqualTo(2);
        assertThat(summary.currencySummaries()).hasSize(1);
        CurrencySummary usd = summary.currencySummaries().get(0);
        assertThat(usd.currency()).isEqualTo("USD");
        assertThat(usd.costBasis()).isEqualByComparingTo("1500");
        assertThat(usd.marketValue()).isEqualByComparingTo("1900");
        assertThat(usd.gainLoss()).isEqualByComparingTo("400");
        assertThat(usd.gainLossPercent()).isEqualByComparingTo("26.67");
    }

    @Test
    void shouldGroupHoldingsByCurrencySeparately() {
        HoldingGainLoss usdHolding = gainLoss(20L, "1000", "1200", "USD");
        HoldingGainLoss inrHolding = gainLoss(21L, "50000", "55000", "INR");
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenReturn(List.of(usdHolding, inrHolding));

        PortfolioSummary summary = useCase.getSummary(10L);

        assertThat(summary.currencySummaries()).hasSize(2);
        assertThat(summary.currencySummaries()).extracting(CurrencySummary::currency)
                .containsExactlyInAnyOrder("USD", "INR");
    }

    @Test
    void shouldReturnZeroPercentWhenCostBasisIsZero() {
        HoldingGainLoss freeHolding = gainLoss(20L, "0", "100", "USD");
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenReturn(List.of(freeHolding));

        PortfolioSummary summary = useCase.getSummary(10L);

        assertThat(summary.currencySummaries().get(0).gainLossPercent()).isEqualByComparingTo("0");
    }

    private static HoldingGainLoss gainLoss(Long securityId, String costBasis, String marketValue, String currency) {
        BigDecimal cost = new BigDecimal(costBasis);
        BigDecimal market = new BigDecimal(marketValue);
        Money costBasisMoney = new Money(cost, currency);
        Money marketValueMoney = new Money(market, currency);
        Money gainLossMoney = new Money(market.subtract(cost), currency);
        return new HoldingGainLoss(
                securityId, BigDecimal.ONE, costBasisMoney, marketValueMoney, costBasisMoney, marketValueMoney,
                gainLossMoney, BigDecimal.ZERO);
    }
}
