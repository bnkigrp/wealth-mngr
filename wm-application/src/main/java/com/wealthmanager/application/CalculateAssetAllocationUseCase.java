package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.AssetClassAllocation;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CalculateAssetAllocationUseCase {

    private static final int PERCENT_SCALE = 2;

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final HoldingRepositoryPort holdingRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;

    public CalculateAssetAllocationUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.holdingRepositoryPort = holdingRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
    }

    public List<AssetClassAllocation> calculateAssetAllocation(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        List<Holding> holdings = holdingRepositoryPort.findByPortfolioId(portfolioId);

        Map<String, BigDecimal> totalsByCurrency = new TreeMap<>();
        Map<ClassCurrencyKey, BigDecimal> valueByClassAndCurrency = new TreeMap<>();
        for (Holding holding : holdings) {
            Security security = securityRepositoryPort
                    .findById(holding.securityId())
                    .orElseThrow(() -> new NotFoundException("Security not found: " + holding.securityId()));
            String currency = holding.lastPrice().currency();
            BigDecimal marketValue = holding.quantity().multiply(holding.lastPrice().amount());

            totalsByCurrency.merge(currency, marketValue, BigDecimal::add);
            valueByClassAndCurrency.merge(
                    new ClassCurrencyKey(security.assetClass(), currency), marketValue, BigDecimal::add);
        }

        return valueByClassAndCurrency.entrySet().stream()
                .map(entry -> toAllocation(entry, totalsByCurrency.get(entry.getKey().currency())))
                .toList();
    }

    private static AssetClassAllocation toAllocation(
            Map.Entry<ClassCurrencyKey, BigDecimal> entry, BigDecimal totalForCurrency) {
        BigDecimal marketValue = entry.getValue();
        BigDecimal percent = totalForCurrency.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : marketValue
                        .divide(totalForCurrency, PERCENT_SCALE + 2, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(PERCENT_SCALE, RoundingMode.HALF_UP);
        return new AssetClassAllocation(entry.getKey().assetClass(), entry.getKey().currency(), marketValue, percent);
    }

    private record ClassCurrencyKey(AssetClass assetClass, String currency) implements Comparable<ClassCurrencyKey> {

        @Override
        public int compareTo(ClassCurrencyKey other) {
            int currencyComparison = currency.compareTo(other.currency);
            return currencyComparison != 0 ? currencyComparison : assetClass.compareTo(other.assetClass);
        }
    }
}
