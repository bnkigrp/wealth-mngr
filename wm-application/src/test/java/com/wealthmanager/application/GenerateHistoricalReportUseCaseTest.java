package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.HistoricalReportData;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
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
class GenerateHistoricalReportUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase;

    @Mock
    private PortfolioReportPort portfolioReportPort;

    private GenerateHistoricalReportUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GenerateHistoricalReportUseCase(
                portfolioRepositoryPort, getPortfolioSnapshotsUseCase, portfolioReportPort,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.generateExcelReport(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldBuildReportDataAndDelegateToReportPort() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        Money money = new Money(new BigDecimal("1000"), "USD");
        PortfolioSnapshot snapshot = new PortfolioSnapshot(1L, 10L, LocalDate.parse("2026-01-15"), money, money, money, NOW);
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L)).thenReturn(List.of(snapshot));

        byte[] expectedBytes = {1, 2, 3};
        when(portfolioReportPort.generateHistoricalReport(any())).thenReturn(expectedBytes);

        byte[] result = useCase.generateExcelReport(10L);

        assertThat(result).isEqualTo(expectedBytes);

        ArgumentCaptor<HistoricalReportData> captor = ArgumentCaptor.forClass(HistoricalReportData.class);
        verify(portfolioReportPort).generateHistoricalReport(captor.capture());
        HistoricalReportData data = captor.getValue();
        assertThat(data.portfolioId()).isEqualTo(10L);
        assertThat(data.portfolioName()).isEqualTo("Retirement");
        assertThat(data.generatedAt()).isEqualTo(NOW);
        assertThat(data.snapshots()).containsExactly(snapshot);
    }
}
