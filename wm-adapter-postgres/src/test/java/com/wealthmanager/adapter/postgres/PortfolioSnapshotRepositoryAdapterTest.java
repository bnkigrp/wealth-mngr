package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration.builder;

import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.domain.User;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class PortfolioSnapshotRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private UserRepositoryAdapter userAdapter;

    @Autowired
    private PortfolioRepositoryAdapter portfolioAdapter;

    @Autowired
    private PortfolioSnapshotRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        Long portfolioId = createPortfolio();
        PortfolioSnapshot snapshot = new PortfolioSnapshot(
                null,
                portfolioId,
                LocalDate.parse("2026-01-15"),
                new Money(new BigDecimal("10000"), "USD"),
                new Money(new BigDecimal("8000"), "USD"),
                new Money(new BigDecimal("2000"), "USD"),
                NOW);

        PortfolioSnapshot saved = adapter.save(snapshot);

        assertThat(saved.id()).isNotNull();
        assertThat(adapter.findById(saved.id()))
                .get()
                .usingRecursiveComparison()
                .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .isEqualTo(saved);
    }

    @Test
    void shouldFindByPortfolioId() {
        Long portfolioId = createPortfolio();
        PortfolioSnapshot saved = adapter.save(new PortfolioSnapshot(
                null,
                portfolioId,
                LocalDate.parse("2026-02-01"),
                new Money(new BigDecimal("5000"), "USD"),
                new Money(new BigDecimal("4000"), "USD"),
                new Money(new BigDecimal("1000"), "USD"),
                NOW));

        List<PortfolioSnapshot> found = adapter.findByPortfolioId(portfolioId);

        assertThat(found)
                .usingRecursiveFieldByFieldElementComparator(
                        builder().withComparatorForType(BigDecimal::compareTo, BigDecimal.class).build())
                .containsExactly(saved);
    }

    @Test
    void shouldFindByPortfolioIdAndSnapshotDate() {
        Long portfolioId = createPortfolio();
        PortfolioSnapshot saved = adapter.save(new PortfolioSnapshot(
                null,
                portfolioId,
                LocalDate.parse("2026-03-01"),
                new Money(new BigDecimal("7000"), "USD"),
                new Money(new BigDecimal("6000"), "USD"),
                new Money(new BigDecimal("1000"), "USD"),
                NOW));

        assertThat(adapter.findByPortfolioIdAndSnapshotDate(portfolioId, LocalDate.parse("2026-03-01")))
                .get()
                .usingRecursiveComparison()
                .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .isEqualTo(saved);
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByPortfolioId(-1L)).isEmpty();
        assertThat(adapter.findByPortfolioIdAndSnapshotDate(-1L, LocalDate.parse("2026-01-01"))).isEmpty();
    }

    private Long createPortfolio() {
        Long userId = userAdapter
                .save(new User(null, "user-" + UUID.randomUUID() + "@example.com", "Snapshot Owner", NOW, NOW))
                .id();
        return portfolioAdapter.save(new Portfolio(null, userId, "Snapshots-" + UUID.randomUUID(), NOW, NOW)).id();
    }
}
