package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.PositionMapper;
import com.wealthmanager.adapter.postgres.repository.PositionRepository;
import com.wealthmanager.domain.Position;
import com.wealthmanager.ports.PositionRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PositionRepositoryAdapter implements PositionRepositoryPort {

    private final PositionRepository repository;
    private final PositionMapper mapper;

    public PositionRepositoryAdapter(PositionRepository repository, PositionMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Position save(Position position) {
        return mapper.toDomain(repository.save(mapper.toEntity(position)));
    }

    @Override
    public Optional<Position> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Position> findByPortfolioId(Long portfolioId) {
        return repository.findByPortfolioId(portfolioId).stream().map(mapper::toDomain).toList();
    }
}
