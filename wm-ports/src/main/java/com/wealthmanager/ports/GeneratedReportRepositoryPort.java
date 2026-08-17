package com.wealthmanager.ports;

import com.wealthmanager.domain.GeneratedReport;
import java.util.List;
import java.util.Optional;

public interface GeneratedReportRepositoryPort {

    GeneratedReport save(GeneratedReport generatedReport);

    Optional<GeneratedReport> findById(Long id);

    List<GeneratedReport> findByPortfolioId(Long portfolioId);
}
