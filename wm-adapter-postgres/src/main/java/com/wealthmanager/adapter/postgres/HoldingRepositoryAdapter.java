package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.HoldingMapper;
import com.wealthmanager.adapter.postgres.repository.HoldingRepository;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.ports.HoldingRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class HoldingRepositoryAdapter implements HoldingRepositoryPort {

    private final HoldingRepository repository;
    private final HoldingMapper mapper;

    public HoldingRepositoryAdapter(HoldingRepository repository, HoldingMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Holding save(Holding holding) {
        return mapper.toDomain(repository.save(mapper.toEntity(holding)));
    }

    @Override
    public Optional<Holding> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Holding> findByPortfolioId(Long portfolioId) {
        return repository.findByPortfolioId(portfolioId).stream().map(mapper::toDomain).toList();
    }
}
