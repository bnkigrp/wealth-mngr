package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.GeneratedReportEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeneratedReportRepository extends JpaRepository<GeneratedReportEntity, Long> {

    List<GeneratedReportEntity> findByPortfolioId(Long portfolioId);
}
