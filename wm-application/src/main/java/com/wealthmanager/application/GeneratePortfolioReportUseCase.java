package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.HoldingGainLoss;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.PortfolioReportData;
import com.wealthmanager.domain.PortfolioReportRow;
import com.wealthmanager.domain.PortfolioSummary;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.time.Clock;
import java.util.List;

public class GeneratePortfolioReportUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final CalculateGainLossUseCase calculateGainLossUseCase;
    private final GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;
    private final PortfolioReportPort portfolioReportPort;
    private final Clock clock;

    public GeneratePortfolioReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            CalculateGainLossUseCase calculateGainLossUseCase,
            GetPortfolioSummaryUseCase getPortfolioSummaryUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.calculateGainLossUseCase = calculateGainLossUseCase;
        this.getPortfolioSummaryUseCase = getPortfolioSummaryUseCase;
        this.portfolioReportPort = portfolioReportPort;
        this.clock = clock;
    }

    public byte[] generateExcelReport(Long portfolioId) {
        Portfolio portfolio = portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        List<HoldingGainLoss> holdingGainLosses = calculateGainLossUseCase.calculateGainLoss(portfolioId);
        List<PortfolioReportRow> rows = holdingGainLosses.stream().map(this::toReportRow).toList();

        PortfolioSummary summary = getPortfolioSummaryUseCase.getSummary(portfolioId);

        PortfolioReportData data = new PortfolioReportData(
                portfolioId, portfolio.name(), clock.instant(), rows, summary.currencySummaries());
        return portfolioReportPort.generatePortfolioSummaryReport(data);
    }

    private PortfolioReportRow toReportRow(HoldingGainLoss holdingGainLoss) {
        Security security = securityRepositoryPort
                .findById(holdingGainLoss.securityId())
                .orElseThrow(() -> new NotFoundException("Security not found: " + holdingGainLoss.securityId()));
        return new PortfolioReportRow(
                security.symbol(),
                security.name(),
                holdingGainLoss.quantity(),
                holdingGainLoss.averagePrice(),
                holdingGainLoss.lastPrice(),
                holdingGainLoss.costBasis(),
                holdingGainLoss.marketValue(),
                holdingGainLoss.gainLoss(),
                holdingGainLoss.gainLossPercent());
    }
}
