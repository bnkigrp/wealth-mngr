package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.OrderMapper;
import com.wealthmanager.adapter.postgres.repository.OrderRepository;
import com.wealthmanager.domain.Order;
import com.wealthmanager.ports.OrderRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class OrderRepositoryAdapter implements OrderRepositoryPort {

    private final OrderRepository repository;
    private final OrderMapper mapper;

    public OrderRepositoryAdapter(OrderRepository repository, OrderMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Order save(Order order) {
        return mapper.toDomain(repository.save(mapper.toEntity(order)));
    }

    @Override
    public Optional<Order> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Order> findByPortfolioId(Long portfolioId) {
        return repository.findByPortfolioId(portfolioId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Order> findByBrokerOrderId(String brokerOrderId) {
        return repository.findByBrokerOrderId(brokerOrderId).map(mapper::toDomain);
    }
}
