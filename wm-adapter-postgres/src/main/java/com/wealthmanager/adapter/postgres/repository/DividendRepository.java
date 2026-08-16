package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.DividendEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DividendRepository extends JpaRepository<DividendEntity, Long> {

    List<DividendEntity> findByPortfolioId(Long portfolioId);
}
