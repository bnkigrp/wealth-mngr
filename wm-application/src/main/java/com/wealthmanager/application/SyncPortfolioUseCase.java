package com.wealthmanager.application;

import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.Position;
import com.wealthmanager.domain.Trade;
import java.util.List;

public class SyncPortfolioUseCase {

    private final SyncHoldingsUseCase syncHoldingsUseCase;
    private final SyncPositionsUseCase syncPositionsUseCase;
    private final SyncOrdersUseCase syncOrdersUseCase;
    private final SyncTradesUseCase syncTradesUseCase;

    public SyncPortfolioUseCase(
            SyncHoldingsUseCase syncHoldingsUseCase,
            SyncPositionsUseCase syncPositionsUseCase,
            SyncOrdersUseCase syncOrdersUseCase,
            SyncTradesUseCase syncTradesUseCase) {
        this.syncHoldingsUseCase = syncHoldingsUseCase;
        this.syncPositionsUseCase = syncPositionsUseCase;
        this.syncOrdersUseCase = syncOrdersUseCase;
        this.syncTradesUseCase = syncTradesUseCase;
    }

    public PortfolioSyncResult syncPortfolio(Long portfolioId, Long brokerAccountId) {
        List<Holding> holdings = syncHoldingsUseCase.syncHoldings(portfolioId, brokerAccountId);
        List<Position> positions = syncPositionsUseCase.syncPositions(portfolioId, brokerAccountId);
        List<Order> orders = syncOrdersUseCase.syncOrders(portfolioId, brokerAccountId);
        List<Trade> trades = syncTradesUseCase.syncTrades(portfolioId, brokerAccountId);
        return new PortfolioSyncResult(holdings, positions, orders, trades);
    }

    public record PortfolioSyncResult(
            List<Holding> holdings, List<Position> positions, List<Order> orders, List<Trade> trades) {
    }
}
