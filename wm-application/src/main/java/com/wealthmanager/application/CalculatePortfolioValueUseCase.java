package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

public class CalculatePortfolioValueUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final HoldingRepositoryPort holdingRepositoryPort;

    public CalculatePortfolioValueUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, HoldingRepositoryPort holdingRepositoryPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.holdingRepositoryPort = holdingRepositoryPort;
    }

    public Map<String, BigDecimal> calculatePortfolioValue(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        Map<String, BigDecimal> totalsByCurrency = new TreeMap<>();
        for (Holding holding : holdingRepositoryPort.findByPortfolioId(portfolioId)) {
            String currency = holding.lastPrice().currency();
            BigDecimal marketValue = holding.quantity().multiply(holding.lastPrice().amount());
            totalsByCurrency.merge(currency, marketValue, BigDecimal::add);
        }
        return totalsByCurrency;
    }
}
