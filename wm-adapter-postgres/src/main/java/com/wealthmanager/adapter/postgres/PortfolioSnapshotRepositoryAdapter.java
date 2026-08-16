package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.PortfolioSnapshotMapper;
import com.wealthmanager.adapter.postgres.repository.PortfolioSnapshotRepository;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.ports.PortfolioSnapshotRepositoryPort;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PortfolioSnapshotRepositoryAdapter implements PortfolioSnapshotRepositoryPort {

    private final PortfolioSnapshotRepository repository;
    private final PortfolioSnapshotMapper mapper;

    public PortfolioSnapshotRepositoryAdapter(
            PortfolioSnapshotRepository repository, PortfolioSnapshotMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public PortfolioSnapshot save(PortfolioSnapshot portfolioSnapshot) {
        return mapper.toDomain(repository.save(mapper.toEntity(portfolioSnapshot)));
    }

    @Override
    public Optional<PortfolioSnapshot> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<PortfolioSnapshot> findByPortfolioId(Long portfolioId) {
        return repository.findByPortfolioId(portfolioId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<PortfolioSnapshot> findByPortfolioIdAndSnapshotDate(Long portfolioId, LocalDate snapshotDate) {
        return repository.findByPortfolioIdAndSnapshotDate(portfolioId, snapshotDate).map(mapper::toDomain);
    }
}
