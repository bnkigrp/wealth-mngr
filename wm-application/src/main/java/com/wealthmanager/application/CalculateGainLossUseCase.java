package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.HoldingGainLoss;
import com.wealthmanager.domain.Money;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class CalculateGainLossUseCase {

    private static final int PERCENT_SCALE = 2;

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final HoldingRepositoryPort holdingRepositoryPort;

    public CalculateGainLossUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, HoldingRepositoryPort holdingRepositoryPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.holdingRepositoryPort = holdingRepositoryPort;
    }

    public List<HoldingGainLoss> calculateGainLoss(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        return holdingRepositoryPort.findByPortfolioId(portfolioId).stream()
                .map(CalculateGainLossUseCase::toGainLoss)
                .toList();
    }

    private static HoldingGainLoss toGainLoss(Holding holding) {
        BigDecimal costBasisAmount = holding.averagePrice().amount().multiply(holding.quantity());
        BigDecimal marketValueAmount = holding.lastPrice().amount().multiply(holding.quantity());
        BigDecimal gainLossAmount = marketValueAmount.subtract(costBasisAmount);
        BigDecimal gainLossPercent = costBasisAmount.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : gainLossAmount
                        .divide(costBasisAmount, PERCENT_SCALE + 2, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(PERCENT_SCALE, RoundingMode.HALF_UP);

        String currency = holding.lastPrice().currency();
        return new HoldingGainLoss(
                holding.securityId(),
                holding.quantity(),
                holding.averagePrice(),
                holding.lastPrice(),
                new Money(costBasisAmount, currency),
                new Money(marketValueAmount, currency),
                new Money(gainLossAmount, currency),
                gainLossPercent);
    }
}
