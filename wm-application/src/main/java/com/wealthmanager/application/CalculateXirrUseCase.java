package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PortfolioSummary;
import com.wealthmanager.domain.Trade;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.domain.XirrResult;
import com.wealthmanager.ports.TradeRepositoryPort;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CalculateXirrUseCase {

    private static final int PERCENT_SCALE = 2;
    private static final int MAX_ITERATIONS = 100;
    private static final double CONVERGENCE_TOLERANCE = 1e-6;
    private static final double MIN_RATE = -0.999999;
    private static final double INITIAL_RATE_GUESS = 0.1;

    private final GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;
    private final TradeRepositoryPort tradeRepositoryPort;
    private final Clock clock;

    public CalculateXirrUseCase(
            GetPortfolioSummaryUseCase getPortfolioSummaryUseCase,
            TradeRepositoryPort tradeRepositoryPort,
            Clock clock) {
        this.getPortfolioSummaryUseCase = getPortfolioSummaryUseCase;
        this.tradeRepositoryPort = tradeRepositoryPort;
        this.clock = clock;
    }

    public XirrResult calculateXirr(Long portfolioId) {
        PortfolioSummary summary = getPortfolioSummaryUseCase.getSummary(portfolioId);
        List<CurrencySummary> currencySummaries = summary.currencySummaries();
        if (currencySummaries.size() != 1) {
            throw new ConflictException(
                    "Cannot calculate XIRR for a portfolio with " + currencySummaries.size()
                            + " currencies; expected exactly 1");
        }
        CurrencySummary currencySummary = currencySummaries.get(0);

        List<Trade> trades = tradeRepositoryPort.findByPortfolioId(portfolioId);
        if (trades.isEmpty()) {
            throw new ConflictException("At least one trade is required to calculate XIRR");
        }
        for (Trade trade : trades) {
            if (!trade.price().currency().equals(currencySummary.currency())) {
                throw new ConflictException("Cannot calculate XIRR across trades with different currencies");
            }
        }

        LocalDate asOfDate = LocalDate.now(clock);
        List<CashFlow> cashFlows = new ArrayList<>();
        for (Trade trade : trades) {
            LocalDate tradeDate = LocalDate.ofInstant(trade.tradedAt(), clock.getZone());
            BigDecimal amount = trade.quantity().multiply(trade.price().amount());
            BigDecimal signedAmount = trade.transactionType() == TransactionType.BUY ? amount.negate() : amount;
            cashFlows.add(new CashFlow(tradeDate, signedAmount.doubleValue()));
        }
        cashFlows.add(new CashFlow(asOfDate, currencySummary.marketValue().doubleValue()));

        double rate = solveXirr(cashFlows);
        BigDecimal xirrPercent = BigDecimal.valueOf(rate * 100).setScale(PERCENT_SCALE, RoundingMode.HALF_UP);

        return new XirrResult(
                portfolioId, asOfDate, new Money(currencySummary.marketValue(), currencySummary.currency()), xirrPercent);
    }

    private static double solveXirr(List<CashFlow> cashFlows) {
        LocalDate baseDate = cashFlows.stream().map(CashFlow::date).min(Comparator.naturalOrder()).orElseThrow();

        double rate = INITIAL_RATE_GUESS;
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            double npv = 0;
            double npvDerivative = 0;
            for (CashFlow cashFlow : cashFlows) {
                double years = ChronoUnit.DAYS.between(baseDate, cashFlow.date()) / 365.0;
                double discountFactor = Math.pow(1 + rate, years);
                npv += cashFlow.amount() / discountFactor;
                npvDerivative += -years * cashFlow.amount() / (discountFactor * (1 + rate));
            }
            if (Math.abs(npv) < CONVERGENCE_TOLERANCE) {
                return rate;
            }
            if (npvDerivative == 0) {
                break;
            }
            double nextRate = rate - npv / npvDerivative;
            rate = nextRate <= MIN_RATE ? (rate + MIN_RATE) / 2 : nextRate;
        }
        throw new ConflictException("Unable to calculate XIRR: the calculation did not converge");
    }

    private record CashFlow(LocalDate date, double amount) {
    }
}
