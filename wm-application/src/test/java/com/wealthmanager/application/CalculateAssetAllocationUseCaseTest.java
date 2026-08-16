package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.AssetClassAllocation;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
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
class CalculateAssetAllocationUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private HoldingRepositoryPort holdingRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    private CalculateAssetAllocationUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculateAssetAllocationUseCase(
                portfolioRepositoryPort, holdingRepositoryPort, securityRepositoryPort);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.calculateAssetAllocation(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnEmptyListWhenNoHoldings() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());

        assertThat(useCase.calculateAssetAllocation(10L)).isEmpty();
    }

    @Test
    void shouldGroupByAssetClassWithinSameCurrency() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        Holding equityHolding = holding(20L, 30L, "10", "100", "USD");
        Holding etfHolding = holding(21L, 31L, "5", "40", "USD");
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(equityHolding, etfHolding));

        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security(30L, AssetClass.EQUITY)));
        when(securityRepositoryPort.findById(31L)).thenReturn(Optional.of(security(31L, AssetClass.ETF)));

        List<AssetClassAllocation> result = useCase.calculateAssetAllocation(10L);

        assertThat(result).hasSize(2);
        AssetClassAllocation equity = result.stream()
                .filter(a -> a.assetClass() == AssetClass.EQUITY)
                .findFirst()
                .orElseThrow();
        assertThat(equity.marketValue()).isEqualByComparingTo("1000");
        assertThat(equity.percentOfCurrency()).isEqualByComparingTo("83.33");

        AssetClassAllocation etf = result.stream()
                .filter(a -> a.assetClass() == AssetClass.ETF)
                .findFirst()
                .orElseThrow();
        assertThat(etf.marketValue()).isEqualByComparingTo("200");
        assertThat(etf.percentOfCurrency()).isEqualByComparingTo("16.67");
    }

    @Test
    void shouldGroupSeparatelyByCurrency() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        Holding usdHolding = holding(20L, 30L, "10", "100", "USD");
        Holding inrHolding = holding(21L, 31L, "100", "500", "INR");
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(usdHolding, inrHolding));

        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security(30L, AssetClass.EQUITY)));
        when(securityRepositoryPort.findById(31L)).thenReturn(Optional.of(security(31L, AssetClass.EQUITY)));

        List<AssetClassAllocation> result = useCase.calculateAssetAllocation(10L);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(a -> a.percentOfCurrency().compareTo(new BigDecimal("100.00")) == 0);
    }

    @Test
    void shouldThrowWhenSecurityNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(holding(20L, 30L, "10", "100", "USD")));
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.calculateAssetAllocation(10L)).isInstanceOf(NotFoundException.class);
    }

    private static Holding holding(Long id, Long securityId, String quantity, String priceAmount, String currency) {
        Money price = new Money(new BigDecimal(priceAmount), currency);
        return new Holding(id, 10L, securityId, new BigDecimal(quantity), price, price, NOW, NOW);
    }

    private static Security security(Long id, AssetClass assetClass) {
        return new Security(id, "INE00000000" + id, "SYM" + id, Exchange.NSE, "Security " + id, assetClass, NOW, NOW);
    }
}
