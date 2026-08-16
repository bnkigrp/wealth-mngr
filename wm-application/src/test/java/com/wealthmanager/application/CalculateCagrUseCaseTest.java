package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.CagrResult;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PortfolioSnapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalculateCagrUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private GetPortfolioSnapshotsUseCase getPortfolioSnapshotsUseCase;

    private CalculateCagrUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CalculateCagrUseCase(getPortfolioSnapshotsUseCase);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        assertThatThrownBy(() -> useCase.calculateCagr(10L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowWhenFewerThanTwoSnapshots() {
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L))
                .thenReturn(List.of(snapshot(LocalDate.parse("2026-01-01"), "1000")));

        assertThatThrownBy(() -> useCase.calculateCagr(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldThrowWhenSpanIsZeroDays() {
        LocalDate sameDate = LocalDate.parse("2026-01-01");
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L))
                .thenReturn(List.of(snapshot(sameDate, "1000"), snapshot(sameDate, "1200")));

        assertThatThrownBy(() -> useCase.calculateCagr(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldThrowWhenBeginValueIsZero() {
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L)).thenReturn(List.of(
                snapshot(LocalDate.parse("2025-01-01"), "0"), snapshot(LocalDate.parse("2026-01-01"), "1000")));

        assertThatThrownBy(() -> useCase.calculateCagr(10L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void shouldCalculatePositiveCagrWhenValueDoublesOverOneYear() {
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L)).thenReturn(List.of(
                snapshot(LocalDate.parse("2025-01-15"), "1000"), snapshot(LocalDate.parse("2026-01-15"), "2000")));

        CagrResult result = useCase.calculateCagr(10L);

        assertThat(result.portfolioId()).isEqualTo(10L);
        assertThat(result.startValue().amount()).isEqualByComparingTo("1000");
        assertThat(result.endValue().amount()).isEqualByComparingTo("2000");
        assertThat(result.cagrPercent()).isCloseTo(new BigDecimal("100.00"), Offset.offset(new BigDecimal("1.00")));
    }

    @Test
    void shouldCalculateNegativeCagrWhenValueHalvesOverOneYear() {
        when(getPortfolioSnapshotsUseCase.getSnapshots(10L)).thenReturn(List.of(
                snapshot(LocalDate.parse("2025-01-15"), "1000"), snapshot(LocalDate.parse("2026-01-15"), "500")));

        CagrResult result = useCase.calculateCagr(10L);

        assertThat(result.cagrPercent()).isCloseTo(new BigDecimal("-50.00"), Offset.offset(new BigDecimal("1.00")));
    }

    private static PortfolioSnapshot snapshot(LocalDate date, String value) {
        Money money = new Money(new BigDecimal(value), "USD");
        return new PortfolioSnapshot(1L, 10L, date, money, money, money, NOW);
    }
}
