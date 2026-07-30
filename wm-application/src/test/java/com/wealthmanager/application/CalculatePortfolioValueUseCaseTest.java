package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalculatePortfolioValueUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private HoldingRepositoryPort holdingRepositoryPort;

    private CalculatePortfolioValueUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculatePortfolioValueUseCase(portfolioRepositoryPort, holdingRepositoryPort);
    }

    @Test
    void shouldReturnEmptyMapForPortfolioWithNoHoldings() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());

        assertThat(useCase.calculatePortfolioValue(10L)).isEmpty();
    }

    @Test
    void shouldSumHoldingsInTheSameCurrency() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Holding holdingOne = holding(20L, new BigDecimal("10"), new BigDecimal("100"), "USD");
        Holding holdingTwo = holding(21L, new BigDecimal("5"), new BigDecimal("50"), "USD");
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(holdingOne, holdingTwo));

        Map<String, BigDecimal> result = useCase.calculatePortfolioValue(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get("USD")).isEqualByComparingTo("1250");
    }

    @Test
    void shouldGroupHoldingsByCurrencySeparately() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Holding usdHolding = holding(20L, new BigDecimal("10"), new BigDecimal("100"), "USD");
        Holding inrHolding = holding(21L, new BigDecimal("100"), new BigDecimal("500"), "INR");
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(usdHolding, inrHolding));

        Map<String, BigDecimal> result = useCase.calculatePortfolioValue(10L);

        assertThat(result).hasSize(2);
        assertThat(result.get("USD")).isEqualByComparingTo("1000");
        assertThat(result.get("INR")).isEqualByComparingTo("50000");
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.calculatePortfolioValue(99L)).isInstanceOf(NotFoundException.class);
    }

    private static Holding holding(Long id, BigDecimal quantity, BigDecimal lastPriceAmount, String currency) {
        Money price = new Money(lastPriceAmount, currency);
        return new Holding(id, 10L, 30L, quantity, price, price, NOW, NOW);
    }
}
