package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.PortfolioEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioRepository extends JpaRepository<PortfolioEntity, Long> {

    List<PortfolioEntity> findByUserId(Long userId);
}
