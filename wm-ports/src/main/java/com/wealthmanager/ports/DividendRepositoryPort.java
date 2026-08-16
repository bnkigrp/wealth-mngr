package com.wealthmanager.ports;

import com.wealthmanager.domain.Dividend;
import java.util.List;
import java.util.Optional;

public interface DividendRepositoryPort {

    Dividend save(Dividend dividend);

    Optional<Dividend> findById(Long id);

    List<Dividend> findByPortfolioId(Long portfolioId);
}
