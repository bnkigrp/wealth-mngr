package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.domain.Money;
import com.wealthmanager.ports.DividendRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class DividendService {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final SecurityRepositoryPort securityRepositoryPort;
    private final DividendRepositoryPort dividendRepositoryPort;
    private final Clock clock;

    public DividendService(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            DividendRepositoryPort dividendRepositoryPort,
            Clock clock) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.securityRepositoryPort = securityRepositoryPort;
        this.dividendRepositoryPort = dividendRepositoryPort;
        this.clock = clock;
    }

    public Dividend addDividend(Long portfolioId, Long securityId, Money amount, LocalDate paymentDate) {
        requirePortfolio(portfolioId);
        requireSecurity(securityId);

        Instant now = clock.instant();
        return dividendRepositoryPort.save(new Dividend(null, portfolioId, securityId, amount, paymentDate, now, now));
    }

    public List<Dividend> listDividends(Long portfolioId) {
        requirePortfolio(portfolioId);
        return dividendRepositoryPort.findByPortfolioId(portfolioId);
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
