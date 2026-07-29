package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.PortfolioSnapshotEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshotEntity, Long> {

    List<PortfolioSnapshotEntity> findByPortfolioId(Long portfolioId);
}
