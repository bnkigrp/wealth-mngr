package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import com.wealthmanager.domain.GeneratedReport;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class GeneratedReportRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private UserRepositoryAdapter userAdapter;

    @Autowired
    private PortfolioRepositoryAdapter portfolioAdapter;

    @Autowired
    private GeneratedReportRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        Long portfolioId = createPortfolio();
        byte[] content = {1, 2, 3, 4};
        GeneratedReport report = new GeneratedReport(
                null, portfolioId, "PORTFOLIO_SUMMARY", "portfolio-report.xlsx", content, NOW);

        GeneratedReport saved = adapter.save(report);

        assertThat(saved.id()).isNotNull();
        GeneratedReport found = adapter.findById(saved.id()).orElseThrow();
        assertThat(found.portfolioId()).isEqualTo(portfolioId);
        assertThat(found.reportType()).isEqualTo("PORTFOLIO_SUMMARY");
        assertThat(found.filename()).isEqualTo("portfolio-report.xlsx");
        assertThat(found.content()).isEqualTo(content);
        assertThat(found.generatedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldFindByPortfolioId() {
        Long portfolioId = createPortfolio();
        byte[] content = {5, 6, 7};
        GeneratedReport saved = adapter.save(
                new GeneratedReport(null, portfolioId, "DIVIDEND", "dividends.xlsx", content, NOW));

        List<GeneratedReport> found = adapter.findByPortfolioId(portfolioId);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).id()).isEqualTo(saved.id());
        assertThat(found.get(0).content()).isEqualTo(content);
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByPortfolioId(-1L)).isEmpty();
    }

    private Long createPortfolio() {
        Long userId = userAdapter
                .save(new User(null, "user-" + UUID.randomUUID() + "@example.com", "Report Owner", NOW, NOW))
                .id();
        return portfolioAdapter.save(new Portfolio(null, userId, "Reports-" + UUID.randomUUID(), NOW, NOW)).id();
    }
}
