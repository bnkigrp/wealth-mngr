package com.wealthmanager.application;

import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduledReportGenerationUseCase {

    private static final String PORTFOLIO_SUMMARY_REPORT_TYPE = "PORTFOLIO_SUMMARY";

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final GeneratePortfolioReportUseCase generatePortfolioReportUseCase;
    private final GeneratedReportRepositoryPort generatedReportRepositoryPort;
    private final Clock clock;

    public ScheduledReportGenerationUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            GeneratePortfolioReportUseCase generatePortfolioReportUseCase,
            GeneratedReportRepositoryPort generatedReportRepositoryPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.generatePortfolioReportUseCase = generatePortfolioReportUseCase;
        this.generatedReportRepositoryPort = generatedReportRepositoryPort;
        this.clock = clock;
    }

    public List<GenerationOutcome> generateAllPortfolioReports() {
        List<GenerationOutcome> outcomes = new ArrayList<>();
        for (Portfolio portfolio : portfolioRepositoryPort.findAll()) {
            outcomes.add(generateOne(portfolio.id()));
        }
        return outcomes;
    }

    private GenerationOutcome generateOne(Long portfolioId) {
        try {
            byte[] content = generatePortfolioReportUseCase.generateExcelReport(portfolioId);
            String filename = "portfolio-" + portfolioId + "-report-" + LocalDate.now(clock) + ".xlsx";
            generatedReportRepositoryPort.save(new GeneratedReport(
                    null, portfolioId, PORTFOLIO_SUMMARY_REPORT_TYPE, filename, content, clock.instant()));
            return GenerationOutcome.success(portfolioId);
        } catch (RuntimeException e) {
            return GenerationOutcome.failure(portfolioId, e.getMessage());
        }
    }

    public record GenerationOutcome(Long portfolioId, boolean success, String errorMessage) {

        static GenerationOutcome success(Long portfolioId) {
            return new GenerationOutcome(portfolioId, true, null);
        }

        static GenerationOutcome failure(Long portfolioId, String errorMessage) {
            return new GenerationOutcome(portfolioId, false, errorMessage);
        }
    }
}
