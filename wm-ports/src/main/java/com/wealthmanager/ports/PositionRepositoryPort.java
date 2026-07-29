package com.wealthmanager.ports;

import com.wealthmanager.domain.Position;
import java.util.List;
import java.util.Optional;

public interface PositionRepositoryPort {

    Position save(Position position);

    Optional<Position> findById(Long id);

    List<Position> findByPortfolioId(Long portfolioId);
}
