package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.HoldingGainLoss;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.PortfolioReportData;
import com.wealthmanager.domain.PortfolioSummary;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GeneratePortfolioReportUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private CalculateGainLossUseCase calculateGainLossUseCase;

    @Mock
    private GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;

    @Mock
    private PortfolioReportPort portfolioReportPort;

    private GeneratePortfolioReportUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GeneratePortfolioReportUseCase(
                portfolioRepositoryPort, securityRepositoryPort, calculateGainLossUseCase,
                getPortfolioSummaryUseCase, portfolioReportPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.generateExcelReport(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowWhenSecurityNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Money price = new Money(new BigDecimal("100"), "USD");
        HoldingGainLoss gainLoss = new HoldingGainLoss(30L, BigDecimal.TEN, price, price, price, price, price, BigDecimal.ZERO);
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenReturn(List.of(gainLoss));
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.generateExcelReport(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldBuildReportDataAndDelegateToReportPort() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        Money avgPrice = new Money(new BigDecimal("100"), "USD");
        Money lastPrice = new Money(new BigDecimal("150"), "USD");
        Money costBasis = new Money(new BigDecimal("1000"), "USD");
        Money marketValue = new Money(new BigDecimal("1500"), "USD");
        Money gainLossAmount = new Money(new BigDecimal("500"), "USD");
        HoldingGainLoss gainLoss = new HoldingGainLoss(
                30L, BigDecimal.TEN, avgPrice, lastPrice, costBasis, marketValue, gainLossAmount,
                new BigDecimal("50.00"));
        when(calculateGainLossUseCase.calculateGainLoss(10L)).thenReturn(List.of(gainLoss));

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security));

        CurrencySummary currencySummary = new CurrencySummary(
                "USD", new BigDecimal("1500"), new BigDecimal("1000"), new BigDecimal("500"), new BigDecimal("50.00"));
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenReturn(new PortfolioSummary(10L, 1, List.of(currencySummary)));

        byte[] expectedBytes = {1, 2, 3};
        when(portfolioReportPort.generatePortfolioSummaryReport(any())).thenReturn(expectedBytes);

        byte[] result = useCase.generateExcelReport(10L);

        assertThat(result).isEqualTo(expectedBytes);

        ArgumentCaptor<PortfolioReportData> captor = ArgumentCaptor.forClass(PortfolioReportData.class);
        verify(portfolioReportPort).generatePortfolioSummaryReport(captor.capture());
        PortfolioReportData data = captor.getValue();
        assertThat(data.portfolioId()).isEqualTo(10L);
        assertThat(data.portfolioName()).isEqualTo("Retirement");
        assertThat(data.generatedAt()).isEqualTo(NOW);
        assertThat(data.rows()).hasSize(1);
        assertThat(data.rows().get(0).symbol()).isEqualTo("INFY");
        assertThat(data.rows().get(0).securityName()).isEqualTo("Infosys");
        assertThat(data.currencySummaries()).containsExactly(currencySummary);
    }
}
