package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.CapitalGain;
import com.wealthmanager.domain.CapitalGainsReportData;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GenerateCapitalGainsReportUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final CalculateCapitalGainsUseCase calculateCapitalGainsUseCase;
    private final PortfolioReportPort portfolioReportPort;
    private final Clock clock;

    public GenerateCapitalGainsReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            CalculateCapitalGainsUseCase calculateCapitalGainsUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.calculateCapitalGainsUseCase = calculateCapitalGainsUseCase;
        this.portfolioReportPort = portfolioReportPort;
        this.clock = clock;
    }

    public byte[] generateExcelReport(Long portfolioId) {
        Portfolio portfolio = portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        List<CapitalGain> capitalGains = calculateCapitalGainsUseCase.calculateCapitalGains(portfolioId);

        Map<String, BigDecimal> totalsByCurrency = new TreeMap<>();
        for (CapitalGain capitalGain : capitalGains) {
            totalsByCurrency.merge(
                    capitalGain.realizedGain().currency(), capitalGain.realizedGain().amount(), BigDecimal::add);
        }

        CapitalGainsReportData data = new CapitalGainsReportData(
                portfolioId, portfolio.name(), clock.instant(), capitalGains, totalsByCurrency);
        return portfolioReportPort.generateCapitalGainsReport(data);
    }
}
