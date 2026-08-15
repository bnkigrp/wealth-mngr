package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScheduledPortfolioSyncUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private SyncPortfolioUseCase syncPortfolioUseCase;

    private ScheduledPortfolioSyncUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ScheduledPortfolioSyncUseCase(
                brokerAccountRepositoryPort, portfolioRepositoryPort, syncPortfolioUseCase);
    }

    @Test
    void shouldReturnEmptyWhenNoConnectedAccounts() {
        when(brokerAccountRepositoryPort.findAllConnected()).thenReturn(List.of());

        List<ScheduledPortfolioSyncUseCase.SyncOutcome> outcomes = useCase.syncAllConnectedAccounts();

        assertThat(outcomes).isEmpty();
    }

    @Test
    void shouldSyncEveryPortfolioOwnedByEachConnectedAccountsUser() {
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findAllConnected()).thenReturn(List.of(connected));

        Portfolio portfolioA = new Portfolio(10L, 1L, "Retirement", NOW, NOW);
        Portfolio portfolioB = new Portfolio(11L, 1L, "Taxable", NOW, NOW);
        when(portfolioRepositoryPort.findByUserId(1L)).thenReturn(List.of(portfolioA, portfolioB));

        List<ScheduledPortfolioSyncUseCase.SyncOutcome> outcomes = useCase.syncAllConnectedAccounts();

        assertThat(outcomes).hasSize(2);
        assertThat(outcomes).allMatch(ScheduledPortfolioSyncUseCase.SyncOutcome::success);
        assertThat(outcomes).extracting(ScheduledPortfolioSyncUseCase.SyncOutcome::portfolioId)
                .containsExactlyInAnyOrder(10L, 11L);
    }

    @Test
    void shouldRecordFailureAndContinueWithRemainingPairsWhenOneSyncThrows() {
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findAllConnected()).thenReturn(List.of(connected));

        Portfolio portfolioA = new Portfolio(10L, 1L, "Retirement", NOW, NOW);
        Portfolio portfolioB = new Portfolio(11L, 1L, "Taxable", NOW, NOW);
        when(portfolioRepositoryPort.findByUserId(1L)).thenReturn(List.of(portfolioA, portfolioB));

        when(syncPortfolioUseCase.syncPortfolio(10L, 20L)).thenThrow(new ConflictException("token expired"));

        List<ScheduledPortfolioSyncUseCase.SyncOutcome> outcomes = useCase.syncAllConnectedAccounts();

        assertThat(outcomes).hasSize(2);
        ScheduledPortfolioSyncUseCase.SyncOutcome failed = outcomes.stream()
                .filter(outcome -> outcome.portfolioId().equals(10L))
                .findFirst()
                .orElseThrow();
        assertThat(failed.success()).isFalse();
        assertThat(failed.errorMessage()).isEqualTo("token expired");

        ScheduledPortfolioSyncUseCase.SyncOutcome succeeded = outcomes.stream()
                .filter(outcome -> outcome.portfolioId().equals(11L))
                .findFirst()
                .orElseThrow();
        assertThat(succeeded.success()).isTrue();
    }
}
