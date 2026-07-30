package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.TradeRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class TradeService {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final TradeRepositoryPort tradeRepositoryPort;
    private final Clock clock;

    public TradeService(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            TradeRepositoryPort tradeRepositoryPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.tradeRepositoryPort = tradeRepositoryPort;
        this.clock = clock;
    }

    public Trade addTrade(
            Long portfolioId,
            Long securityId,
            Long orderId,
            String brokerTradeId,
            TransactionType transactionType,
            BigDecimal quantity,
            Money price,
            Instant tradedAt) {
        requirePortfolio(portfolioId);
        requireSecurity(securityId);

        Instant now = clock.instant();
        return tradeRepositoryPort.save(new Trade(
                null, orderId, portfolioId, securityId, brokerTradeId, transactionType, quantity, price, tradedAt,
                now, now));
    }

    public List<Trade> listTrades(Long portfolioId) {
        requirePortfolio(portfolioId);
        return tradeRepositoryPort.findByPortfolioId(portfolioId);
    }

    private void requirePortfolio(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));
    }

    private void requireSecurity(Long securityId) {
        securityRepositoryPort
                .findById(securityId)
                .orElseThrow(() -> new NotFoundException("Security not found: " + securityId));
    }
}
