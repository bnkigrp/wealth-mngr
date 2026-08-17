package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class PortfolioRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private UserRepositoryAdapter userAdapter;

    @Autowired
    private PortfolioRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        Long userId = createUser();
        Portfolio portfolio = new Portfolio(null, userId, "Retirement", NOW, NOW);

        Portfolio saved = adapter.save(portfolio);

        assertThat(saved.id()).isNotNull();
        assertThat(adapter.findById(saved.id())).contains(saved);
    }

    @Test
    void shouldFindByUserId() {
        Long userId = createUser();
        Portfolio saved = adapter.save(new Portfolio(null, userId, "Growth", NOW, NOW));

        List<Portfolio> found = adapter.findByUserId(userId);

        assertThat(found).containsExactly(saved);
    }

    @Test
    void shouldFindAll() {
        Long userId = createUser();
        Portfolio saved = adapter.save(new Portfolio(null, userId, "Diversified", NOW, NOW));

        assertThat(adapter.findAll()).contains(saved);
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByUserId(-1L)).isEmpty();
    }

    private Long createUser() {
        return userAdapter.save(new User(null, "user-" + UUID.randomUUID() + "@example.com", "Portfolio Owner", NOW, NOW))
                .id();
    }
}
