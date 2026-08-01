package com.wealthmanager.adapter.postgres.repository;

import com.wealthmanager.adapter.postgres.entity.OrderEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findByPortfolioId(Long portfolioId);

    Optional<OrderEntity> findByBrokerOrderId(String brokerOrderId);
}
