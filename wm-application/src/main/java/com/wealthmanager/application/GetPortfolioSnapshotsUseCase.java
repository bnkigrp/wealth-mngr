package com.wealthmanager.application;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PortfolioSnapshotRepositoryPort;
import java.util.Comparator;
import java.util.List;

public class GetPortfolioSnapshotsUseCase {

    private final PortfolioRepositoryPort portfolioRepositoryPort;
    private final PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort;

    public GetPortfolioSnapshotsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort) {
        this.portfolioRepositoryPort = portfolioRepositoryPort;
        this.portfolioSnapshotRepositoryPort = portfolioSnapshotRepositoryPort;
    }

    public List<PortfolioSnapshot> getSnapshots(Long portfolioId) {
        portfolioRepositoryPort
                .findById(portfolioId)
                .orElseThrow(() -> new NotFoundException("Portfolio not found: " + portfolioId));

        return portfolioSnapshotRepositoryPort.findByPortfolioId(portfolioId).stream()
                .sorted(Comparator.comparing(PortfolioSnapshot::snapshotDate))
                .toList();
    }
}
