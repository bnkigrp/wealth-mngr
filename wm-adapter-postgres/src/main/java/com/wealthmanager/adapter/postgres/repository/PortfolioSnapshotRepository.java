package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.PortfolioSnapshotEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshotEntity, Long> {

    List<PortfolioSnapshotEntity> findByPortfolioId(Long portfolioId);

    Optional<PortfolioSnapshotEntity> findByPortfolioIdAndSnapshotDate(Long portfolioId, LocalDate snapshotDate);
}
