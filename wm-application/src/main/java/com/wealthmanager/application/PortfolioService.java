package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Position;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PositionRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.UserRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class PortfolioService {

    private final UserRepositoryPort userRepositoryPort;
    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final HoldingRepositoryPort holdingRepositoryPort;
    private final PositionRepositoryPort positionRepositoryPort;
    private final Clock clock;

    public PortfolioService(
            UserRepositoryPort userRepositoryPort,
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            PositionRepositoryPort positionRepositoryPort,
            Clock clock) {
        this.userRepositoryPort = userRepositoryPort;
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.holdingRepositoryPort = holdingRepositoryPort;
        this.positionRepositoryPort = positionRepositoryPort;
        this.clock = clock;
    }

    public Portfolio createPortfolio(Long userId, String name) {
        userRepositoryPort.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));

        Instant now = clock.instant();
        return portfolioRepositoryPort.save(new Portfolio(null, userId, name, now, now));
    }

    public List<Portfolio> listPortfolios(Long userId) {
        return portfolioRepositoryPort.findByUserId(userId);
    }

    public List<Holding> listHoldings(Long portfolioId) {
        requirePortfolio(portfolioId);
        return holdingRepositoryPort.findByPortfolioId(portfolioId);
    }

    public List<Position> listPositions(Long portfolioId) {
        requirePortfolio(portfolioId);
        return positionRepositoryPort.findByPortfolioId(portfolioId);
    }

    public Holding addHolding(Long portfolioId, Long securityId, BigDecimal quantity, Money averagePrice, Money lastPrice) {
        requirePortfolio(portfolioId);
        requireSecurity(securityId);

        Instant now = clock.instant();
        return holdingRepositoryPort.save(
                new Holding(null, portfolioId, securityId, quantity, averagePrice, lastPrice, now, now));
    }

    public Position addPosition(
            Long portfolioId,
            Long securityId,
            PositionType positionType,
            BigDecimal quantity,
            Money averagePrice,
            Money lastPrice) {
        requirePortfolio(portfolioId);
        requireSecurity(securityId);

        Instant now = clock.instant();
        return positionRepositoryPort.save(new Position(
                null, portfolioId, securityId, positionType, quantity, averagePrice, lastPrice, now, now));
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
