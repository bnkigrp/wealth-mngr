package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.GeneratedReportMapper;
import com.wealthmanager.adapter.postgres.repository.GeneratedReportRepository;
import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class GeneratedReportRepositoryAdapter implements GeneratedReportRepositoryPort {

    private final GeneratedReportRepository repository;
    private final GeneratedReportMapper mapper;

    public GeneratedReportRepositoryAdapter(GeneratedReportRepository repository, GeneratedReportMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public GeneratedReport save(GeneratedReport generatedReport) {
        return mapper.toDomain(repository.save(mapper.toEntity(generatedReport)));
    }

    @Override
    public Optional<GeneratedReport> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<GeneratedReport> findByPortfolioId(Long portfolioId) {
        return repository.findByPortfolioId(portfolioId).stream().map(mapper::toDomain).toList();
    }
}
