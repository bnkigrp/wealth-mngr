package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.domain.PortfolioSummary;
import com.wealthmanager.ports.PortfolioSnapshotRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RecordPortfolioSnapshotUseCase {

    private final GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;
    private final PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort;
    private final Clock clock;

    public RecordPortfolioSnapshotUseCase(
            GetPortfolioSummaryUseCase getPortfolioSummaryUseCase,
            PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort,
            Clock clock) {
        this.getPortfolioSummaryUseCase = getPortfolioSummaryUseCase;
        this.portfolioSnapshotRepositoryPort = portfolioSnapshotRepositoryPort;
        this.clock = clock;
    }

    public PortfolioSnapshot recordSnapshot(Long portfolioId) {
        PortfolioSummary summary = getPortfolioSummaryUseCase.getSummary(portfolioId);
        List<CurrencySummary> currencySummaries = summary.currencySummaries();
        if (currencySummaries.size() != 1) {
            throw new ConflictException(
                    "Cannot record a snapshot for a portfolio with " + currencySummaries.size()
                            + " currencies; expected exactly 1");
        }
        CurrencySummary currencySummary = currencySummaries.get(0);

        LocalDate today = LocalDate.now(clock);
        Instant now = clock.instant();
        Money totalValue = new Money(currencySummary.marketValue(), currencySummary.currency());
        Money totalInvestment = new Money(currencySummary.costBasis(), currencySummary.currency());
        Money totalPnl = new Money(currencySummary.gainLoss(), currencySummary.currency());

        Optional<PortfolioSnapshot> existing =
                portfolioSnapshotRepositoryPort.findByPortfolioIdAndSnapshotDate(portfolioId, today);
        PortfolioSnapshot toSave = existing
                .map(current -> new PortfolioSnapshot(
                        current.id(), portfolioId, today, totalValue, totalInvestment, totalPnl, current.createdAt()))
                .orElseGet(() -> new PortfolioSnapshot(
                        null, portfolioId, today, totalValue, totalInvestment, totalPnl, now));
        return portfolioSnapshotRepositoryPort.save(toSave);
    }
}
