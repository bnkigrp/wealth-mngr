package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScheduledReportGenerationUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private GeneratePortfolioReportUseCase generatePortfolioReportUseCase;

    @Mock
    private GeneratedReportRepositoryPort generatedReportRepositoryPort;

    private ScheduledReportGenerationUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ScheduledReportGenerationUseCase(
                portfolioRepositoryPort, generatePortfolioReportUseCase, generatedReportRepositoryPort,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldReturnEmptyWhenNoPortfolios() {
        when(portfolioRepositoryPort.findAll()).thenReturn(List.of());

        assertThat(useCase.generateAllPortfolioReports()).isEmpty();
    }

    @Test
    void shouldGenerateAndSaveReportForEachPortfolio() {
        Portfolio portfolioA = new Portfolio(10L, 1L, "Retirement", NOW, NOW);
        Portfolio portfolioB = new Portfolio(11L, 1L, "Growth", NOW, NOW);
        when(portfolioRepositoryPort.findAll()).thenReturn(List.of(portfolioA, portfolioB));

        byte[] contentA = {1, 2, 3};
        byte[] contentB = {4, 5, 6};
        when(generatePortfolioReportUseCase.generateExcelReport(10L)).thenReturn(contentA);
        when(generatePortfolioReportUseCase.generateExcelReport(11L)).thenReturn(contentB);
        when(generatedReportRepositoryPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        List<ScheduledReportGenerationUseCase.GenerationOutcome> outcomes = useCase.generateAllPortfolioReports();

        assertThat(outcomes).hasSize(2);
        assertThat(outcomes).allMatch(ScheduledReportGenerationUseCase.GenerationOutcome::success);

        ArgumentCaptor<GeneratedReport> captor = ArgumentCaptor.forClass(GeneratedReport.class);
        verify(generatedReportRepositoryPort, times(2)).save(captor.capture());
        List<GeneratedReport> saved = captor.getAllValues();
        assertThat(saved).extracting(GeneratedReport::portfolioId).containsExactlyInAnyOrder(10L, 11L);
        assertThat(saved).extracting(GeneratedReport::reportType).containsOnly("PORTFOLIO_SUMMARY");
        assertThat(saved).extracting(GeneratedReport::generatedAt).containsOnly(NOW);
    }

    @Test
    void shouldRecordFailureAndContinueWithRemainingPortfoliosWhenOneGenerationThrows() {
        Portfolio portfolioA = new Portfolio(10L, 1L, "Retirement", NOW, NOW);
        Portfolio portfolioB = new Portfolio(11L, 1L, "Growth", NOW, NOW);
        when(portfolioRepositoryPort.findAll()).thenReturn(List.of(portfolioA, portfolioB));

        when(generatePortfolioReportUseCase.generateExcelReport(10L))
                .thenThrow(new RuntimeException("boom"));
        byte[] contentB = {4, 5, 6};
        when(generatePortfolioReportUseCase.generateExcelReport(11L)).thenReturn(contentB);
        when(generatedReportRepositoryPort.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        List<ScheduledReportGenerationUseCase.GenerationOutcome> outcomes = useCase.generateAllPortfolioReports();

        assertThat(outcomes).hasSize(2);
        ScheduledReportGenerationUseCase.GenerationOutcome failed = outcomes.stream()
                .filter(outcome -> outcome.portfolioId().equals(10L))
                .findFirst()
                .orElseThrow();
        assertThat(failed.success()).isFalse();
        assertThat(failed.errorMessage()).isEqualTo("boom");

        ScheduledReportGenerationUseCase.GenerationOutcome succeeded = outcomes.stream()
                .filter(outcome -> outcome.portfolioId().equals(11L))
                .findFirst()
                .orElseThrow();
        assertThat(succeeded.success()).isTrue();
    }
}
