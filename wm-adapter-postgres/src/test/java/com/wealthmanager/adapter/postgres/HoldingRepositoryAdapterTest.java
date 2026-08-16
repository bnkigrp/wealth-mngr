package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration.builder;

import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.User;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class HoldingRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private UserRepositoryAdapter userAdapter;

    @Autowired
    private PortfolioRepositoryAdapter portfolioAdapter;

    @Autowired
    private SecurityRepositoryAdapter securityAdapter;

    @Autowired
    private HoldingRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        Long portfolioId = createPortfolio();
        Long securityId = createSecurity();
        Holding holding = new Holding(
                null,
                portfolioId,
                securityId,
                new BigDecimal("10"),
                new Money(new BigDecimal("150.50"), "USD"),
                new Money(new BigDecimal("155.25"), "USD"),
                NOW,
                NOW);

        Holding saved = adapter.save(holding);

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
        Long securityId = createSecurity();
        Holding saved = adapter.save(new Holding(
                null,
                portfolioId,
                securityId,
                new BigDecimal("5"),
                new Money(new BigDecimal("100"), "USD"),
                new Money(new BigDecimal("110"), "USD"),
                NOW,
                NOW));

        List<Holding> found = adapter.findByPortfolioId(portfolioId);

        assertThat(found)
                .usingRecursiveFieldByFieldElementComparator(
                        builder().withComparatorForType(BigDecimal::compareTo, BigDecimal.class).build())
                .containsExactly(saved);
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByPortfolioId(-1L)).isEmpty();
    }

    private Long createPortfolio() {
        Long userId = userAdapter
                .save(new User(null, "user-" + UUID.randomUUID() + "@example.com", "Holder", NOW, NOW))
                .id();
        return portfolioAdapter.save(new Portfolio(null, userId, "Holdings-" + UUID.randomUUID(), NOW, NOW)).id();
    }

    private Long createSecurity() {
        String isin = "IN" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        return securityAdapter.save(new Security(null, isin, "SYM" + isin.substring(2, 8), Exchange.NSE, "Test Security", AssetClass.EQUITY, NOW, NOW)).id();
    }
}
