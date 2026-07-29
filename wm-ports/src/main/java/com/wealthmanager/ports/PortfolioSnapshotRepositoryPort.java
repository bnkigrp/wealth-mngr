package com.wealthmanager.ports;

import com.wealthmanager.domain.PortfolioSnapshot;
import java.util.List;
import java.util.Optional;

public interface PortfolioSnapshotRepositoryPort {

    PortfolioSnapshot save(PortfolioSnapshot portfolioSnapshot);

    Optional<PortfolioSnapshot> findById(Long id);

    List<PortfolioSnapshot> findByPortfolioId(Long portfolioId);
}
