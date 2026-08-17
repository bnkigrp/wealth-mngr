package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;

public class DownloadGeneratedReportUseCase {

    private final GeneratedReportRepositoryPort generatedReportRepositoryPort;

    public DownloadGeneratedReportUseCase(GeneratedReportRepositoryPort generatedReportRepositoryPort) {
        this.generatedReportRepositoryPort = generatedReportRepositoryPort;
    }

    public GeneratedReport download(Long portfolioId, Long reportId) {
        GeneratedReport report = generatedReportRepositoryPort
                .findById(reportId)
                .orElseThrow(() -> new NotFoundException("Generated report not found: " + reportId));

        if (!report.portfolioId().equals(portfolioId)) {
            throw new NotFoundException("Generated report not found: " + reportId);
        }

        return report;
    }
}
