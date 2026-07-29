package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.TradeEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeRepository extends JpaRepository<TradeEntity, Long> {

    List<TradeEntity> findByPortfolioId(Long portfolioId);
}
