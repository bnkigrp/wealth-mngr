package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.PositionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PositionRepository extends JpaRepository<PositionEntity, Long> {

    List<PositionEntity> findByPortfolioId(Long portfolioId);
}
