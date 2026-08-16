package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.domain.PortfolioSummary;
import com.wealthmanager.ports.PortfolioSnapshotRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecordPortfolioSnapshotUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");
    private static final LocalDate TODAY = LocalDate.parse("2026-01-15");

    @Mock
    private GetPortfolioSummaryUseCase getPortfolioSummaryUseCase;

    @Mock
    private PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort;

    private RecordPortfolioSnapshotUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RecordPortfolioSnapshotUseCase(
                getPortfolioSummaryUseCase, portfolioSnapshotRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        assertThatThrownBy(() -> useCase.recordSnapshot(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowWhenPortfolioHasNoHoldings() {
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenReturn(new PortfolioSummary(10L, 0, List.of()));

        assertThatThrownBy(() -> useCase.recordSnapshot(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldThrowWhenPortfolioHasMultipleCurrencies() {
        CurrencySummary usd = new CurrencySummary(
                "USD", new BigDecimal("1000"), new BigDecimal("900"), new BigDecimal("100"), new BigDecimal("11.11"));
        CurrencySummary inr = new CurrencySummary(
                "INR", new BigDecimal("50000"), new BigDecimal("45000"), new BigDecimal("5000"), new BigDecimal("11.11"));
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenReturn(new PortfolioSummary(10L, 2, List.of(usd, inr)));

        assertThatThrownBy(() -> useCase.recordSnapshot(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldCreateNewSnapshotWhenNoneExistsForToday() {
        CurrencySummary usd = new CurrencySummary(
                "USD", new BigDecimal("1500"), new BigDecimal("1000"), new BigDecimal("500"), new BigDecimal("50.00"));
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenReturn(new PortfolioSummary(10L, 1, List.of(usd)));
        when(portfolioSnapshotRepositoryPort.findByPortfolioIdAndSnapshotDate(10L, TODAY)).thenReturn(Optional.empty());

        PortfolioSnapshot saved = new PortfolioSnapshot(
                1L, 10L, TODAY, null, null, null, NOW);
        when(portfolioSnapshotRepositoryPort.save(any())).thenReturn(saved);

        PortfolioSnapshot result = useCase.recordSnapshot(10L);

        assertThat(result).isEqualTo(saved);

        ArgumentCaptor<PortfolioSnapshot> captor = ArgumentCaptor.forClass(PortfolioSnapshot.class);
        verify(portfolioSnapshotRepositoryPort).save(captor.capture());
        PortfolioSnapshot toSave = captor.getValue();
        assertThat(toSave.id()).isNull();
        assertThat(toSave.portfolioId()).isEqualTo(10L);
        assertThat(toSave.snapshotDate()).isEqualTo(TODAY);
        assertThat(toSave.totalValue().amount()).isEqualByComparingTo("1500");
        assertThat(toSave.totalValue().currency()).isEqualTo("USD");
        assertThat(toSave.totalInvestment().amount()).isEqualByComparingTo("1000");
        assertThat(toSave.totalPnl().amount()).isEqualByComparingTo("500");
        assertThat(toSave.createdAt()).isEqualTo(NOW);
    }

    @Test
    void shouldUpdateExistingSnapshotForToday() {
        CurrencySummary usd = new CurrencySummary(
                "USD", new BigDecimal("1600"), new BigDecimal("1000"), new BigDecimal("600"), new BigDecimal("60.00"));
        when(getPortfolioSummaryUseCase.getSummary(10L)).thenReturn(new PortfolioSummary(10L, 1, List.of(usd)));

        Instant createdAt = Instant.parse("2026-01-15T01:00:00Z");
        PortfolioSnapshot existing = new PortfolioSnapshot(5L, 10L, TODAY, null, null, null, createdAt);
        when(portfolioSnapshotRepositoryPort.findByPortfolioIdAndSnapshotDate(10L, TODAY))
                .thenReturn(Optional.of(existing));

        PortfolioSnapshot saved = new PortfolioSnapshot(5L, 10L, TODAY, null, null, null, createdAt);
        when(portfolioSnapshotRepositoryPort.save(any())).thenReturn(saved);

        PortfolioSnapshot result = useCase.recordSnapshot(10L);

        assertThat(result.id()).isEqualTo(5L);
        assertThat(result.createdAt()).isEqualTo(createdAt);

        ArgumentCaptor<PortfolioSnapshot> captor = ArgumentCaptor.forClass(PortfolioSnapshot.class);
        verify(portfolioSnapshotRepositoryPort).save(captor.capture());
        PortfolioSnapshot toSave = captor.getValue();
        assertThat(toSave.id()).isEqualTo(5L);
        assertThat(toSave.createdAt()).isEqualTo(createdAt);
        assertThat(toSave.totalValue().amount()).isEqualByComparingTo("1600");
    }
}
