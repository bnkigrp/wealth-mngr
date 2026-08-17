package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetGeneratedReportsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private GeneratedReportRepositoryPort generatedReportRepositoryPort;

    private GetGeneratedReportsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetGeneratedReportsUseCase(portfolioRepositoryPort, generatedReportRepositoryPort);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getReports(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnReportsForPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        List<GeneratedReport> reports = List.of(
                new GeneratedReport(1L, 10L, "PORTFOLIO_SUMMARY", "report.xlsx", new byte[] {1, 2, 3}, NOW));
        when(generatedReportRepositoryPort.findByPortfolioId(10L)).thenReturn(reports);

        assertThat(useCase.getReports(10L)).isEqualTo(reports);
    }
}
