package com.wealthmanager.ports;

import com.wealthmanager.domain.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepositoryPort {

    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findByPortfolioId(Long portfolioId);

    Optional<Order> findByBrokerOrderId(String brokerOrderId);
}
