package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.ports.DividendRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

public class CalculateDividendTotalsUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final DividendRepositoryPort dividendRepositoryPort;

    public CalculateDividendTotalsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, DividendRepositoryPort dividendRepositoryPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.dividendRepositoryPort = dividendRepositoryPort;
    }

    public Map<String, BigDecimal> calculateDividendTotals(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        Map<String, BigDecimal> totalsByCurrency = new TreeMap<>();
        for (Dividend dividend : dividendRepositoryPort.findByPortfolioId(portfolioId)) {
            totalsByCurrency.merge(dividend.amount().currency(), dividend.amount().amount(), BigDecimal::add);
        }
        return totalsByCurrency;
    }
}
