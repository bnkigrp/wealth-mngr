package com.wealthmanager.ports;

import com.wealthmanager.domain.Trade;
import java.util.List;
import java.util.Optional;

public interface TradeRepositoryPort {

    Trade save(Trade trade);

    Optional<Trade> findById(Long id);

    List<Trade> findByPortfolioId(Long portfolioId);

    Optional<Trade> findByBrokerTradeId(String brokerTradeId);
}
