package com.wealthmanager.bootstrap.config;

import com.wealthmanager.application.BrokerAccountService;
import com.wealthmanager.application.CalculateAssetAllocationUseCase;
import com.wealthmanager.application.CalculateCagrUseCase;
import com.wealthmanager.application.CalculateCapitalGainsUseCase;
import com.wealthmanager.application.CalculateGainLossUseCase;
import com.wealthmanager.application.CalculatePortfolioValueUseCase;
import com.wealthmanager.application.CalculateDividendTotalsUseCase;
import com.wealthmanager.application.CalculateXirrUseCase;
import com.wealthmanager.application.DividendService;
import com.wealthmanager.application.DownloadGeneratedReportUseCase;
import com.wealthmanager.application.GenerateCapitalGainsReportUseCase;
import com.wealthmanager.application.GenerateDividendReportUseCase;
import com.wealthmanager.application.GenerateHistoricalReportUseCase;
import com.wealthmanager.application.GeneratePortfolioReportUseCase;
import com.wealthmanager.application.GetBrokerFundsUseCase;
import com.wealthmanager.application.GetBrokerProfileUseCase;
import com.wealthmanager.application.GetGeneratedReportsUseCase;
import com.wealthmanager.application.GetPortfolioLiveQuotesUseCase;
import com.wealthmanager.application.GetPortfolioSnapshotsUseCase;
import com.wealthmanager.application.GetPortfolioSummaryUseCase;
import com.wealthmanager.application.OrderService;
import com.wealthmanager.application.PortfolioService;
import com.wealthmanager.application.RecordPortfolioSnapshotUseCase;
import com.wealthmanager.application.ScheduledPortfolioSyncUseCase;
import com.wealthmanager.application.ScheduledReportGenerationUseCase;
import com.wealthmanager.application.SecurityService;
import com.wealthmanager.application.SyncHoldingsUseCase;
import com.wealthmanager.application.SyncOrdersUseCase;
import com.wealthmanager.application.SyncPortfolioUseCase;
import com.wealthmanager.application.SyncPositionsUseCase;
import com.wealthmanager.application.SyncTradesUseCase;
import com.wealthmanager.application.TradeService;
import com.wealthmanager.application.UserService;
import com.wealthmanager.application.ZerodhaLoginUseCase;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.DividendRepositoryPort;
import com.wealthmanager.ports.GeneratedReportRepositoryPort;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.OrderRepositoryPort;
import com.wealthmanager.ports.PortfolioReportPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PortfolioSnapshotRepositoryPort;
import com.wealthmanager.ports.PositionRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.TradeRepositoryPort;
import com.wealthmanager.ports.UserRepositoryPort;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationServiceConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public PortfolioService portfolioService(
            UserRepositoryPort userRepositoryPort,
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            PositionRepositoryPort positionRepositoryPort,
            Clock clock) {
        return new PortfolioService(
                userRepositoryPort,
                portfolioRepositoryPort,
                securityRepositoryPort,
                holdingRepositoryPort,
                positionRepositoryPort,
                clock);
    }

    @Bean
    public UserService userService(UserRepositoryPort userRepositoryPort, Clock clock) {
        return new UserService(userRepositoryPort, clock);
    }

    @Bean
    public SecurityService securityService(SecurityRepositoryPort securityRepositoryPort, Clock clock) {
        return new SecurityService(securityRepositoryPort, clock);
    }

    @Bean
    public OrderService orderService(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            OrderRepositoryPort orderRepositoryPort,
            Clock clock) {
        return new OrderService(portfolioRepositoryPort, securityRepositoryPort, orderRepositoryPort, clock);
    }

    @Bean
    public TradeService tradeService(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            TradeRepositoryPort tradeRepositoryPort,
            Clock clock) {
        return new TradeService(portfolioRepositoryPort, securityRepositoryPort, tradeRepositoryPort, clock);
    }

    @Bean
    public DividendService dividendService(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            DividendRepositoryPort dividendRepositoryPort,
            Clock clock) {
        return new DividendService(portfolioRepositoryPort, securityRepositoryPort, dividendRepositoryPort, clock);
    }

    @Bean
    public CalculateDividendTotalsUseCase calculateDividendTotalsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, DividendRepositoryPort dividendRepositoryPort) {
        return new CalculateDividendTotalsUseCase(portfolioRepositoryPort, dividendRepositoryPort);
    }

    @Bean
    public BrokerAccountService brokerAccountService(
            UserRepositoryPort userRepositoryPort, BrokerAccountRepositoryPort brokerAccountRepositoryPort, Clock clock) {
        return new BrokerAccountService(userRepositoryPort, brokerAccountRepositoryPort, clock);
    }

    @Bean
    public CalculatePortfolioValueUseCase calculatePortfolioValueUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, HoldingRepositoryPort holdingRepositoryPort) {
        return new CalculatePortfolioValueUseCase(portfolioRepositoryPort, holdingRepositoryPort);
    }

    @Bean
    public CalculateGainLossUseCase calculateGainLossUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, HoldingRepositoryPort holdingRepositoryPort) {
        return new CalculateGainLossUseCase(portfolioRepositoryPort, holdingRepositoryPort);
    }

    @Bean
    public CalculateAssetAllocationUseCase calculateAssetAllocationUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort) {
        return new CalculateAssetAllocationUseCase(portfolioRepositoryPort, holdingRepositoryPort, securityRepositoryPort);
    }

    @Bean
    public GetPortfolioSummaryUseCase getPortfolioSummaryUseCase(CalculateGainLossUseCase calculateGainLossUseCase) {
        return new GetPortfolioSummaryUseCase(calculateGainLossUseCase);
    }

    @Bean
    public CalculateCapitalGainsUseCase calculateCapitalGainsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            TradeRepositoryPort tradeRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort) {
        return new CalculateCapitalGainsUseCase(portfolioRepositoryPort, tradeRepositoryPort, securityRepositoryPort);
    }

    @Bean
    public GenerateCapitalGainsReportUseCase generateCapitalGainsReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            CalculateCapitalGainsUseCase calculateCapitalGainsUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        return new GenerateCapitalGainsReportUseCase(
                portfolioRepositoryPort, calculateCapitalGainsUseCase, portfolioReportPort, clock);
    }

    @Bean
    public GeneratePortfolioReportUseCase generatePortfolioReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            CalculateGainLossUseCase calculateGainLossUseCase,
            GetPortfolioSummaryUseCase getPortfolioSummaryUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        return new GeneratePortfolioReportUseCase(
                portfolioRepositoryPort, securityRepositoryPort, calculateGainLossUseCase,
                getPortfolioSummaryUseCase, portfolioReportPort, clock);
    }

    @Bean
    public GenerateDividendReportUseCase generateDividendReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            DividendService dividendService,
            CalculateDividendTotalsUseCase calculateDividendTotalsUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        return new GenerateDividendReportUseCase(
                portfolioRepositoryPort, securityRepositoryPort, dividendService, calculateDividendTotalsUseCase,
                portfolioReportPort, clock);
    }

    @Bean
    public RecordPortfolioSnapshotUseCase recordPortfolioSnapshotUseCase(
            GetPortfolioSummaryUseCase getPortfolioSummaryUseCase,
            PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort,
            Clock clock) {
        return new RecordPortfolioSnapshotUseCase(getPortfolioSummaryUseCase, portfolioSnapshotRepositoryPort, clock);
    }

    @Bean
    public GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort) {
        return new GetPortfolioSnapshotsUseCase(portfolioRepositoryPort, portfolioSnapshotRepositoryPort);
    }

    @Bean
    public CalculateCagrUseCase calculateCagrUseCase(GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase) {
        return new CalculateCagrUseCase(getPortfolioSnapshotsUseCase);
    }

    @Bean
    public GenerateHistoricalReportUseCase generateHistoricalReportUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase,
            PortfolioReportPort portfolioReportPort,
            Clock clock) {
        return new GenerateHistoricalReportUseCase(
                portfolioRepositoryPort, getPortfolioSnapshotsUseCase, portfolioReportPort, clock);
    }

    @Bean
    public CalculateXirrUseCase calculateXirrUseCase(
            GetPortfolioSummaryUseCase getPortfolioSummaryUseCase,
            TradeRepositoryPort tradeRepositoryPort,
            Clock clock) {
        return new CalculateXirrUseCase(getPortfolioSummaryUseCase, tradeRepositoryPort, clock);
    }

    @Bean
    public ZerodhaLoginUseCase zerodhaLoginUseCase(BrokerPort brokerPort, BrokerAccountService brokerAccountService) {
        return new ZerodhaLoginUseCase(brokerPort, brokerAccountService);
    }

    @Bean
    public SyncHoldingsUseCase syncHoldingsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            SecurityService securityService,
            BrokerPort brokerPort,
            Clock clock) {
        return new SyncHoldingsUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                holdingRepositoryPort,
                securityService,
                brokerPort,
                clock);
    }

    @Bean
    public SyncPositionsUseCase syncPositionsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            PositionRepositoryPort positionRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort,
            Clock clock) {
        return new SyncPositionsUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                positionRepositoryPort,
                securityRepositoryPort,
                brokerPort,
                clock);
    }

    @Bean
    public SyncOrdersUseCase syncOrdersUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            OrderRepositoryPort orderRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort,
            Clock clock) {
        return new SyncOrdersUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                orderRepositoryPort,
                securityRepositoryPort,
                brokerPort,
                clock);
    }

    @Bean
    public GetBrokerFundsUseCase getBrokerFundsUseCase(
            BrokerAccountRepositoryPort brokerAccountRepositoryPort, BrokerPort brokerPort) {
        return new GetBrokerFundsUseCase(brokerAccountRepositoryPort, brokerPort);
    }

    @Bean
    public GetBrokerProfileUseCase getBrokerProfileUseCase(
            BrokerAccountRepositoryPort brokerAccountRepositoryPort, BrokerPort brokerPort) {
        return new GetBrokerProfileUseCase(brokerAccountRepositoryPort, brokerPort);
    }

    @Bean
    public SyncTradesUseCase syncTradesUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            TradeRepositoryPort tradeRepositoryPort,
            OrderRepositoryPort orderRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort,
            Clock clock) {
        return new SyncTradesUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                tradeRepositoryPort,
                orderRepositoryPort,
                securityRepositoryPort,
                brokerPort,
                clock);
    }

    @Bean
    public SyncPortfolioUseCase syncPortfolioUseCase(
            SyncHoldingsUseCase syncHoldingsUseCase,
            SyncPositionsUseCase syncPositionsUseCase,
            SyncOrdersUseCase syncOrdersUseCase,
            SyncTradesUseCase syncTradesUseCase) {
        return new SyncPortfolioUseCase(
                syncHoldingsUseCase, syncPositionsUseCase, syncOrdersUseCase, syncTradesUseCase);
    }

    @Bean
    public ScheduledPortfolioSyncUseCase scheduledPortfolioSyncUseCase(
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            PortfolioRepositoryPort portfolioRepositoryPort,
            SyncPortfolioUseCase syncPortfolioUseCase) {
        return new ScheduledPortfolioSyncUseCase(
                brokerAccountRepositoryPort, portfolioRepositoryPort, syncPortfolioUseCase);
    }

    @Bean
    public ScheduledReportGenerationUseCase scheduledReportGenerationUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            GeneratePortfolioReportUseCase generatePortfolioReportUseCase,
            GeneratedReportRepositoryPort generatedReportRepositoryPort,
            Clock clock) {
        return new ScheduledReportGenerationUseCase(
                portfolioRepositoryPort, generatePortfolioReportUseCase, generatedReportRepositoryPort, clock);
    }

    @Bean
    public GetGeneratedReportsUseCase getGeneratedReportsUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort, GeneratedReportRepositoryPort generatedReportRepositoryPort) {
        return new GetGeneratedReportsUseCase(portfolioRepositoryPort, generatedReportRepositoryPort);
    }

    @Bean
    public DownloadGeneratedReportUseCase downloadGeneratedReportUseCase(
            GeneratedReportRepositoryPort generatedReportRepositoryPort) {
        return new DownloadGeneratedReportUseCase(generatedReportRepositoryPort);
    }

    @Bean
    public GetPortfolioLiveQuotesUseCase getPortfolioLiveQuotesUseCase(
            PortfolioRepositoryPort portfolioRepositoryPort,
            BrokerAccountRepositoryPort brokerAccountRepositoryPort,
            HoldingRepositoryPort holdingRepositoryPort,
            SecurityRepositoryPort securityRepositoryPort,
            BrokerPort brokerPort) {
        return new GetPortfolioLiveQuotesUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                holdingRepositoryPort,
                securityRepositoryPort,
                brokerPort);
    }
}
