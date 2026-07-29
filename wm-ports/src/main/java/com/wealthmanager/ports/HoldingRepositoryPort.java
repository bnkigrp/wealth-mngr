package com.wealthmanager.ports;

import com.wealthmanager.domain.Holding;
import java.util.List;
import java.util.Optional;

public interface HoldingRepositoryPort {

    Holding save(Holding holding);

    Optional<Holding> findById(Long id);

    List<Holding> findByPortfolioId(Long portfolioId);
}
