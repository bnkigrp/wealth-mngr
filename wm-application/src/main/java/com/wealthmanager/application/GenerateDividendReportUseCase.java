package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.domain.DividendReportData;
import com.wealthmanager.domain.DividendReportRow;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.List;
import java.util.Map;

public class GenerateDividendReportUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final DividendService dividendService;
    private final CalculateDividendTotalsUseCase calculateDividendTotalsUseCase;
    private final PortfolioReportPort portfolioReportPort;
    private final Clock clock;

    public GenerateDividendReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            DividendService dividendService,
            CalculateDividendTotalsUseCase calculateDividendTotalsUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.dividendService = dividendService;
        this.calculateDividendTotalsUseCase = calculateDividendTotalsUseCase;
        this.portfolioReportPort = portfolioReportPort;
        this.clock = clock;
    }

    public byte[] generateExcelReport(Long portfolioId) {
        Portfolio portfolio = portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        List<Dividend> dividends = dividendService.listDividends(portfolioId);
        List<DividendReportRow> rows = dividends.stream().map(this::toReportRow).toList();

        Map<String, BigDecimal> totalsByCurrency = calculateDividendTotalsUseCase.calculateDividendTotals(portfolioId);

        DividendReportData data =
                new DividendReportData(portfolioId, portfolio.name(), clock.instant(), rows, totalsByCurrency);
        return portfolioReportPort.generateDividendReport(data);
    }

    private DividendReportRow toReportRow(Dividend dividend) {
        Security security = securityRepositoryPort
                .findById(dividend.securityId())
                .orElseThrow(() -> new NotFoundException("Security not found: " + dividend.securityId()));
        return new DividendReportRow(security.symbol(), security.name(), dividend.amount(), dividend.paymentDate());
    }
}
