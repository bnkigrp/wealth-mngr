package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.HistoricalReportData;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.time.Clock;
import java.util.List;

public class GenerateHistoricalReportUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase;
    private final PortfolioReportPort portfolioReportPort;
    private final Clock clock;

    public GenerateHistoricalReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.getPortfolioSnapshotsUseCase = getPortfolioSnapshotsUseCase;
        this.portfolioReportPort = portfolioReportPort;
        this.clock = clock;
    }

    public byte[] generateExcelReport(Long portfolioId) {
        Portfolio portfolio = portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        List<PortfolioSnapshot> snapshots = getPortfolioSnapshotsUseCase.getSnapshots(portfolioId);

        HistoricalReportData data = new HistoricalReportData(portfolioId, portfolio.name(), clock.instant(), snapshots);
        return portfolioReportPort.generateHistoricalReport(data);
    }
}
