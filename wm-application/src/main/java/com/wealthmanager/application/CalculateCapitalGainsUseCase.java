package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.CapitalGain;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.TradeRepositoryPort;
import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CalculateCapitalGainsUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final TradeRepositoryPort tradeRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;

    public CalculateCapitalGainsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            TradeRepositoryPort tradeRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.tradeRepositoryPort = tradeRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
    }

    public List<CapitalGain> calculateCapitalGains(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        Map<Long, List<Trade>> tradesBySecurity = tradeRepositoryPort.findByPortfolioId(portfolioId).stream()
                .collect(Collectors.groupingBy(Trade::securityId));

        List<CapitalGain> capitalGains = new ArrayList<>();
        for (Map.Entry<Long, List<Trade>> entry : tradesBySecurity.entrySet()) {
            capitalGains.addAll(calculateForSecurity(entry.getKey(), entry.getValue()));
        }

        return capitalGains.stream().sorted(Comparator.comparing(CapitalGain::tradedAt)).toList();
    }

    private List<CapitalGain> calculateForSecurity(Long securityId, List<Trade> trades) {
        Security security = securityRepositoryPort
                .findById(securityId)
                .orElseThrow(() -> new NotFoundException("Security not found: " + securityId));

        List<Trade> sortedTrades = trades.stream().sorted(Comparator.comparing(Trade::tradedAt)).toList();
        Deque<Lot> openLots = new ArrayDeque<>();
        List<CapitalGain> capitalGains = new ArrayList<>();

        for (Trade trade : sortedTrades) {
            if (trade.transactionType() == TransactionType.BUY) {
                openLots.addLast(new Lot(trade.quantity(), trade.price().amount()));
                continue;
            }

            String currency = trade.price().currency();
            BigDecimal remaining = trade.quantity();
            BigDecimal costBasis = BigDecimal.ZERO;
            while (remaining.compareTo(BigDecimal.ZERO) > 0 && !openLots.isEmpty()) {
                Lot lot = openLots.peekFirst();
                BigDecimal matchedQuantity = remaining.min(lot.quantity());
                costBasis = costBasis.add(matchedQuantity.multiply(lot.unitCost()));
                remaining = remaining.subtract(matchedQuantity);
                lot.reduceBy(matchedQuantity);
                if (lot.quantity().compareTo(BigDecimal.ZERO) == 0) {
                    openLots.pollFirst();
                }
            }

            BigDecimal proceeds = trade.quantity().multiply(trade.price().amount());
            BigDecimal realizedGain = proceeds.subtract(costBasis);
            capitalGains.add(new CapitalGain(
                    securityId,
                    security.symbol(),
                    security.name(),
                    trade.quantity(),
                    new Money(proceeds, currency),
                    new Money(costBasis, currency),
                    new Money(realizedGain, currency),
                    trade.tradedAt()));
        }

        return capitalGains;
    }

    private static final class Lot {
        private BigDecimal quantity;
        private final BigDecimal unitCost;

        private Lot(BigDecimal quantity, BigDecimal unitCost) {
            this.quantity = quantity;
            this.unitCost = unitCost;
        }

        private BigDecimal quantity() {
            return quantity;
        }

        private BigDecimal unitCost() {
            return unitCost;
        }

        private void reduceBy(BigDecimal amount) {
            quantity = quantity.subtract(amount);
        }
    }
}
