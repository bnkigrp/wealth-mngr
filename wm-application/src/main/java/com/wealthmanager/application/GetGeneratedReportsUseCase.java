package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.util.List;

public class GetGeneratedReportsUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final GeneratedReportRepositoryPort generatedReportRepositoryPort;

    public GetGeneratedReportsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, GeneratedReportRepositoryPort generatedReportRepositoryPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.generatedReportRepositoryPort = generatedReportRepositoryPort;
    }

    public List<GeneratedReport> getReports(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        return generatedReportRepositoryPort.findByPortfolioId(portfolioId);
    }
}
