package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Security;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SecurityRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private SecurityRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        Security security = new Security(null, uniqueIsin(), "TCS", Exchange.NSE, "Tata Consultancy", AssetClass.EQUITY, NOW, NOW);

        Security saved = adapter.save(security);

        assertThat(saved.id()).isNotNull();
        assertThat(adapter.findById(saved.id())).contains(saved);
    }

    @Test
    void shouldFindByIsin() {
        String isin = uniqueIsin();
        Security saved = adapter.save(new Security(null, isin, "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW));

        Optional<Security> found = adapter.findByIsin(isin);

        assertThat(found).contains(saved);
    }

    @Test
    void shouldFindByExchangeAndSymbol() {
        String symbol = uniqueSymbol();
        Security saved = adapter.save(new Security(null, uniqueIsin(), symbol, Exchange.NSE, "Wipro", AssetClass.EQUITY, NOW, NOW));

        Optional<Security> found = adapter.findByExchangeAndSymbol(Exchange.NSE, symbol);

        assertThat(found).contains(saved);
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByIsin(uniqueIsin())).isEmpty();
        assertThat(adapter.findByExchangeAndSymbol(Exchange.NSE, uniqueSymbol())).isEmpty();
    }

    private static String uniqueIsin() {
        return "IN" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    private static String uniqueSymbol() {
        return "SYM" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
