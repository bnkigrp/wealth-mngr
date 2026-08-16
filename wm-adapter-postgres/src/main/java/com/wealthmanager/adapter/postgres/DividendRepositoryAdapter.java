package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.DividendMapper;
import com.wealthmanager.adapter.postgres.repository.DividendRepository;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.ports.DividendRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DividendRepositoryAdapter implements DividendRepositoryPort {

    private final DividendRepository repository;
    private final DividendMapper mapper;

    public DividendRepositoryAdapter(DividendRepository repository, DividendMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Dividend save(Dividend dividend) {
        return mapper.toDomain(repository.save(mapper.toEntity(dividend)));
    }

    @Override
    public Optional<Dividend> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Dividend> findByPortfolioId(Long portfolioId) {
        return repository.findByPortfolioId(portfolioId).stream().map(mapper::toDomain).toList();
    }
}
