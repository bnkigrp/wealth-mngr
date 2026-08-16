package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration.builder;

import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.domain.User;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class OrderRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private UserRepositoryAdapter userAdapter;

    @Autowired
    private PortfolioRepositoryAdapter portfolioAdapter;

    @Autowired
    private SecurityRepositoryAdapter securityAdapter;

    @Autowired
    private OrderRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        Long portfolioId = createPortfolio();
        Long securityId = createSecurity();
        Order order = new Order(
                null,
                portfolioId,
                securityId,
                uniqueBrokerOrderId(),
                TransactionType.BUY,
                OrderType.LIMIT,
                new BigDecimal("10"),
                new Money(new BigDecimal("99.5"), "USD"),
                OrderStatus.OPEN,
                NOW,
                NOW,
                NOW);

        Order saved = adapter.save(order);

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
        Order saved = adapter.save(new Order(
                null,
                portfolioId,
                securityId,
                uniqueBrokerOrderId(),
                TransactionType.SELL,
                OrderType.MARKET,
                new BigDecimal("2"),
                null,
                OrderStatus.COMPLETE,
                NOW,
                NOW,
                NOW));

        List<Order> found = adapter.findByPortfolioId(portfolioId);

        assertThat(found)
                .usingRecursiveFieldByFieldElementComparator(
                        builder().withComparatorForType(BigDecimal::compareTo, BigDecimal.class).build())
                .containsExactly(saved);
    }

    @Test
    void shouldFindByBrokerOrderId() {
        Long portfolioId = createPortfolio();
        Long securityId = createSecurity();
        String brokerOrderId = uniqueBrokerOrderId();
        Order saved = adapter.save(new Order(
                null,
                portfolioId,
                securityId,
                brokerOrderId,
                TransactionType.BUY,
                OrderType.LIMIT,
                new BigDecimal("10"),
                new Money(new BigDecimal("99.5"), "USD"),
                OrderStatus.OPEN,
                NOW,
                NOW,
                NOW));

        assertThat(adapter.findByBrokerOrderId(brokerOrderId))
                .get()
                .usingRecursiveComparison()
                .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .isEqualTo(saved);
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByPortfolioId(-1L)).isEmpty();
        assertThat(adapter.findByBrokerOrderId(uniqueBrokerOrderId())).isEmpty();
    }

    private Long createPortfolio() {
        Long userId = userAdapter
                .save(new User(null, "user-" + UUID.randomUUID() + "@example.com", "Trader", NOW, NOW))
                .id();
        return portfolioAdapter.save(new Portfolio(null, userId, "Orders-" + UUID.randomUUID(), NOW, NOW)).id();
    }

    private Long createSecurity() {
        String isin = "IN" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        return securityAdapter.save(new Security(null, isin, "SYM" + isin.substring(2, 8), Exchange.NSE, "Test Security", AssetClass.EQUITY, NOW, NOW)).id();
    }

    private static String uniqueBrokerOrderId() {
        return "order-" + UUID.randomUUID();
    }
}
