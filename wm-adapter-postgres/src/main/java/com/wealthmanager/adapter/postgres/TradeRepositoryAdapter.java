package com.wealthmanager.adapter.postgres;

import com.wealthmanager.adapter.postgres.mapper.TradeMapper;
import com.wealthmanager.adapter.postgres.repository.TradeRepository;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.ports.TradeRepositoryPort;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class TradeRepositoryAdapter implements TradeRepositoryPort {

    private final TradeRepository repository;
    private final TradeMapper mapper;

    public TradeRepositoryAdapter(TradeRepository repository, TradeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Trade save(Trade trade) {
        return mapper.toDomain(repository.save(mapper.toEntity(trade)));
    }

    @Override
    public Optional<Trade> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Trade> findByPortfolioId(Long portfolioId) {
        return repository.findByPortfolioId(portfolioId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Trade> findByBrokerTradeId(String brokerTradeId) {
        return repository.findByBrokerTradeId(brokerTradeId).map(mapper::toDomain);
    }
}
