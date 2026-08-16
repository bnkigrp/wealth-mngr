package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.DividendRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalculateDividendTotalsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private DividendRepositoryPort dividendRepositoryPort;

    private CalculateDividendTotalsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculateDividendTotalsUseCase(portfolioRepositoryPort, dividendRepositoryPort);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.calculateDividendTotals(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnEmptyMapWhenNoDividends() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(dividendRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());

        assertThat(useCase.calculateDividendTotals(10L)).isEmpty();
    }

    @Test
    void shouldSumDividendsInTheSameCurrency() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Dividend first = dividend("25.50", "USD");
        Dividend second = dividend("10.00", "USD");
        when(dividendRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(first, second));

        Map<String, BigDecimal> result = useCase.calculateDividendTotals(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get("USD")).isEqualByComparingTo("35.50");
    }

    @Test
    void shouldGroupDividendsByCurrencySeparately() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Dividend usd = dividend("25.50", "USD");
        Dividend inr = dividend("500", "INR");
        when(dividendRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(usd, inr));

        Map<String, BigDecimal> result = useCase.calculateDividendTotals(10L);

        assertThat(result).hasSize(2);
        assertThat(result.get("USD")).isEqualByComparingTo("25.50");
        assertThat(result.get("INR")).isEqualByComparingTo("500");
    }

    private static Dividend dividend(String amount, String currency) {
        return new Dividend(1L, 10L, 20L, new Money(new BigDecimal(amount), currency), LocalDate.parse("2026-01-15"), NOW, NOW);
    }
}
