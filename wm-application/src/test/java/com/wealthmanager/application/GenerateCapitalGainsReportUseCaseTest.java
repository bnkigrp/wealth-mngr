package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.CapitalGain;
import com.wealthmanager.domain.CapitalGainsReportData;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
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
class GenerateCapitalGainsReportUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");
    private static final Instant TRADED_AT = Instant.parse("2025-06-01T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private CalculateCapitalGainsUseCase calculateCapitalGainsUseCase;

    @Mock
    private PortfolioReportPort portfolioReportPort;

    private GenerateCapitalGainsReportUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GenerateCapitalGainsReportUseCase(
                portfolioRepositoryPort, calculateCapitalGainsUseCase, portfolioReportPort,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.generateExcelReport(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldBuildReportDataWithTotalsAndDelegateToReportPort() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        Money proceeds = new Money(new BigDecimal("1500"), "USD");
        Money costBasis = new Money(new BigDecimal("1000"), "USD");
        Money realizedGain = new Money(new BigDecimal("500"), "USD");
        CapitalGain gain = new CapitalGain(30L, "INFY", "Infosys", BigDecimal.TEN, proceeds, costBasis, realizedGain, TRADED_AT);
        when(calculateCapitalGainsUseCase.calculateCapitalGains(10L)).thenReturn(List.of(gain));

        byte[] expectedBytes = {1, 2, 3};
        when(portfolioReportPort.generateCapitalGainsReport(any())).thenReturn(expectedBytes);

        byte[] result = useCase.generateExcelReport(10L);

        assertThat(result).isEqualTo(expectedBytes);

        ArgumentCaptor<CapitalGainsReportData> captor = ArgumentCaptor.forClass(CapitalGainsReportData.class);
        verify(portfolioReportPort).generateCapitalGainsReport(captor.capture());
        CapitalGainsReportData data = captor.getValue();
        assertThat(data.portfolioId()).isEqualTo(10L);
        assertThat(data.portfolioName()).isEqualTo("Retirement");
        assertThat(data.generatedAt()).isEqualTo(NOW);
        assertThat(data.capitalGains()).containsExactly(gain);
        assertThat(data.totalsByCurrency().get("USD")).isEqualByComparingTo("500");
    }
}
