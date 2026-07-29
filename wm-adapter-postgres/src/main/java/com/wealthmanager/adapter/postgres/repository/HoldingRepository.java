package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.HoldingEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HoldingRepository extends JpaRepository<HoldingEntity, Long> {

    List<HoldingEntity> findByPortfolioId(Long portfolioId);
}
