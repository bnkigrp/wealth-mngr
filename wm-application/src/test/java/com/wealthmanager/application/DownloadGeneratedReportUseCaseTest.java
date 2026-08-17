package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DownloadGeneratedReportUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private GeneratedReportRepositoryPort generatedReportRepositoryPort;

    private DownloadGeneratedReportUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new DownloadGeneratedReportUseCase(generatedReportRepositoryPort);
    }

    @Test
    void shouldThrowWhenReportNotFound() {
        when(generatedReportRepositoryPort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.download(10L, 99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowWhenReportBelongsToDifferentPortfolio() {
        GeneratedReport report =
                new GeneratedReport(5L, 20L, "PORTFOLIO_SUMMARY", "report.xlsx", new byte[] {1, 2, 3}, NOW);
        when(generatedReportRepositoryPort.findById(5L)).thenReturn(Optional.of(report));

        assertThatThrownBy(() -> useCase.download(10L, 5L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnReportWhenPortfolioMatches() {
        GeneratedReport report =
                new GeneratedReport(5L, 10L, "PORTFOLIO_SUMMARY", "report.xlsx", new byte[] {1, 2, 3}, NOW);
        when(generatedReportRepositoryPort.findById(5L)).thenReturn(Optional.of(report));

        assertThat(useCase.download(10L, 5L)).isEqualTo(report);
    }
}
