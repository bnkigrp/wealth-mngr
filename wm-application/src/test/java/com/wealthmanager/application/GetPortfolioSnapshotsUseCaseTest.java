package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PortfolioSnapshotRepositoryPort;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetPortfolioSnapshotsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private PortfolioSnapshotRepositoryPort portfolioSnapshotRepositoryPort;

    private GetPortfolioSnapshotsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetPortfolioSnapshotsUseCase(portfolioRepositoryPort, portfolioSnapshotRepositoryPort);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getSnapshots(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnSnapshotsSortedByDateAscending() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));

        PortfolioSnapshot later = snapshot(2L, LocalDate.parse("2026-02-01"));
        PortfolioSnapshot earlier = snapshot(1L, LocalDate.parse("2026-01-01"));
        when(portfolioSnapshotRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(later, earlier));

        List<PortfolioSnapshot> result = useCase.getSnapshots(10L);

        assertThat(result).containsExactly(earlier, later);
    }

    private static PortfolioSnapshot snapshot(Long id, LocalDate date) {
        Money money = new Money(BigDecimal.TEN, "USD");
        return new PortfolioSnapshot(id, 10L, date, money, money, money, NOW);
    }
}
