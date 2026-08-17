package com.wealthmanager.ports;

import com.wealthmanager.domain.Portfolio;
import java.util.List;
import java.util.Optional;

public interface PortfolioRepositoryPort {

    Portfolio save(Portfolio portfolio);

    Optional<Portfolio> findById(Long id);

    List<Portfolio> findByUserId(Long userId);

    List<Portfolio> findAll();
}
