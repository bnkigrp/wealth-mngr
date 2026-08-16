package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.domain.DividendReportData;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GenerateDividendReportUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private DividendService dividendService;

    @Mock
    private CalculateDividendTotalsUseCase calculateDividendTotalsUseCase;

    @Mock
    private PortfolioReportPort portfolioReportPort;

    private GenerateDividendReportUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GenerateDividendReportUseCase(
                portfolioRepositoryPort, securityRepositoryPort, dividendService, calculateDividendTotalsUseCase,
                portfolioReportPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.generateExcelReport(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowWhenSecurityNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Money amount = new Money(new BigDecimal("25.5"), "USD");
        Dividend dividend = new Dividend(1L, 10L, 30L, amount, LocalDate.parse("2026-01-15"), NOW, NOW);
        when(dividendService.listDividends(10L)).thenReturn(List.of(dividend));
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.generateExcelReport(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldBuildReportDataAndDelegateToReportPort() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        Money amount = new Money(new BigDecimal("25.5"), "USD");
        Dividend dividend = new Dividend(1L, 10L, 30L, amount, LocalDate.parse("2026-01-15"), NOW, NOW);
        when(dividendService.listDividends(10L)).thenReturn(List.of(dividend));

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
        when(securityRepositoryPort.findById(30L)).thenReturn(Optional.of(security));

        Map<String, BigDecimal> totals = Map.of("USD", new BigDecimal("25.5"));
        when(calculateDividendTotalsUseCase.calculateDividendTotals(10L)).thenReturn(totals);

        byte[] expectedBytes = {1, 2, 3};
        when(portfolioReportPort.generateDividendReport(any())).thenReturn(expectedBytes);

        byte[] result = useCase.generateExcelReport(10L);

        assertThat(result).isEqualTo(expectedBytes);

        ArgumentCaptor<DividendReportData> captor = ArgumentCaptor.forClass(DividendReportData.class);
        verify(portfolioReportPort).generateDividendReport(captor.capture());
        DividendReportData data = captor.getValue();
        assertThat(data.portfolioId()).isEqualTo(10L);
        assertThat(data.portfolioName()).isEqualTo("Retirement");
        assertThat(data.generatedAt()).isEqualTo(NOW);
        assertThat(data.rows()).hasSize(1);
        assertThat(data.rows().get(0).symbol()).isEqualTo("INFY");
        assertThat(data.rows().get(0).securityName()).isEqualTo("Infosys");
        assertThat(data.totalsByCurrency()).isEqualTo(totals);
    }
}
