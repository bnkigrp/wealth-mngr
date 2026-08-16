package com.wealthmanager.application;

import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.HoldingGainLoss;
import com.wealthmanager.domain.PortfolioSummary;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class GetPortfolioSummaryUseCase {

    private static final int PERCENT_SCALE = 2;

    private final CalculateGainLossUseCase calculateGainLossUseCase;

    public GetPortfolioSummaryUseCase(CalculateGainLossUseCase calculateGainLossUseCase) {
        this.calculateGainLossUseCase = calculateGainLossUseCase;
    }

    public PortfolioSummary getSummary(Long portfolioId) {
        List<HoldingGainLoss> holdingGainLosses = calculateGainLossUseCase.calculateGainLoss(portfolioId);

        Map<String, CurrencyTotals> totalsByCurrency = new TreeMap<>();
        for (HoldingGainLoss holdingGainLoss : holdingGainLosses) {
            totalsByCurrency
                    .computeIfAbsent(holdingGainLoss.marketValue().currency(), currency -> new CurrencyTotals())
                    .accumulate(holdingGainLoss);
        }

        List<CurrencySummary> currencySummaries = totalsByCurrency.entrySet().stream()
                .map(entry -> entry.getValue().toCurrencySummary(entry.getKey()))
                .toList();

        return new PortfolioSummary(portfolioId, holdingGainLosses.size(), currencySummaries);
    }

    private static final class CurrencyTotals {
        private BigDecimal marketValue = BigDecimal.ZERO;
        private BigDecimal costBasis = BigDecimal.ZERO;

        void accumulate(HoldingGainLoss holdingGainLoss) {
            marketValue = marketValue.add(holdingGainLoss.marketValue().amount());
            costBasis = costBasis.add(holdingGainLoss.costBasis().amount());
        }

        CurrencySummary toCurrencySummary(String currency) {
            BigDecimal gainLoss = marketValue.subtract(costBasis);
            BigDecimal gainLossPercent = costBasis.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : gainLoss.divide(costBasis, PERCENT_SCALE + 2, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100))
                            .setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
            return new CurrencySummary(currency, marketValue, costBasis, gainLoss, gainLossPercent);
        }
    }
}
