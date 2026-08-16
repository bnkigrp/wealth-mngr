package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.domain.CagrResult;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PortfolioSnapshot;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class CalculateCagrUseCase {

    private static final int PERCENT_SCALE = 2;
    private static final double DAYS_PER_YEAR = 365.25;

    private final GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase;

    public CalculateCagrUseCase(GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase) {
        this.getPortfolioSnapshotsUseCase = getPortfolioSnapshotsUseCase;
    }

    public CagrResult calculateCagr(Long portfolioId) {
        List<PortfolioSnapshot> snapshots = getPortfolioSnapshotsUseCase.getSnapshots(portfolioId);
        if (snapshots.size() < 2) {
            throw new ConflictException(
                    "At least 2 snapshots are required to calculate CAGR; found " + snapshots.size());
        }

        PortfolioSnapshot first = snapshots.get(0);
        PortfolioSnapshot last = snapshots.get(snapshots.size() - 1);

        if (!first.totalValue().currency().equals(last.totalValue().currency())) {
            throw new ConflictException("Cannot calculate CAGR across snapshots with different currencies");
        }

        long days = ChronoUnit.DAYS.between(first.snapshotDate(), last.snapshotDate());
        if (days <= 0) {
            throw new ConflictException("Snapshots must span more than zero days to calculate CAGR");
        }

        BigDecimal beginValue = first.totalValue().amount();
        BigDecimal endValue = last.totalValue().amount();
        if (beginValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConflictException("Cannot calculate CAGR when the starting value is zero or negative");
        }

        double years = days / DAYS_PER_YEAR;
        double growthRatio = endValue.doubleValue() / beginValue.doubleValue();
        double cagr = Math.pow(growthRatio, 1.0 / years) - 1.0;
        BigDecimal cagrPercent = BigDecimal.valueOf(cagr * 100).setScale(PERCENT_SCALE, RoundingMode.HALF_UP);

        return new CagrResult(
                portfolioId,
                first.snapshotDate(),
                last.snapshotDate(),
                new Money(beginValue, first.totalValue().currency()),
                new Money(endValue, last.totalValue().currency()),
                cagrPercent);
    }
}
