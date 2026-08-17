package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.PortfolioMapper;
import com.wealthmanager.adapter.postgres.repository.PortfolioRepository;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PortfolioRepositoryAdapter implements PortfolioRepositoryPort {

    private final PortfolioRepository repository;
    private final PortfolioMapper mapper;

    public PortfolioRepositoryAdapter(PortfolioRepository repository, PortfolioMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Portfolio save(Portfolio portfolio) {
        return mapper.toDomain(repository.save(mapper.toEntity(portfolio)));
    }

    @Override
    public Optional<Portfolio> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Portfolio> findByUserId(Long userId) {
        return repository.findByUserId(userId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Portfolio> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }
}
