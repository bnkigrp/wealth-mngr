package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class BrokerAccountRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private UserRepositoryAdapter userAdapter;

    @Autowired
    private BrokerAccountRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        Long userId = createUser();
        BrokerAccount brokerAccount = new BrokerAccount(
                null, userId, BrokerName.ZERODHA, uniqueClientId(), BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);

        BrokerAccount saved = adapter.save(brokerAccount);

        assertThat(saved.id()).isNotNull();
        assertThat(adapter.findById(saved.id())).contains(saved);
    }

    @Test
    void shouldFindByUserId() {
        Long userId = createUser();
        BrokerAccount saved = adapter.save(new BrokerAccount(
                null, userId, BrokerName.ZERODHA, uniqueClientId(), BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW));

        List<BrokerAccount> found = adapter.findByUserId(userId);

        assertThat(found).containsExactly(saved);
    }

    @Test
    void shouldFindByBrokerAndClientId() {
        Long userId = createUser();
        String clientId = uniqueClientId();
        BrokerAccount saved = adapter.save(new BrokerAccount(
                null, userId, BrokerName.ZERODHA, clientId, BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW));

        assertThat(adapter.findByBrokerAndClientId(BrokerName.ZERODHA, clientId)).contains(saved);
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByUserId(-1L)).isEmpty();
        assertThat(adapter.findByBrokerAndClientId(BrokerName.ZERODHA, "missing-" + UUID.randomUUID())).isEmpty();
    }

    @Test
    void shouldFindAllConnected() {
        Long userId = createUser();
        BrokerAccount notConnected = adapter.save(new BrokerAccount(
                null, userId, BrokerName.ZERODHA, uniqueClientId(), BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW));
        BrokerAccount connected = adapter.save(new BrokerAccount(
                null, userId, BrokerName.ZERODHA, uniqueClientId(), BrokerAccountStatus.ACTIVE, "access-token", NOW,
                NOW, NOW));

        List<BrokerAccount> found = adapter.findAllConnected();

        assertThat(found).contains(connected);
        assertThat(found).doesNotContain(notConnected);
    }

    private Long createUser() {
        return userAdapter.save(new User(null, "user-" + UUID.randomUUID() + "@example.com", "Broker Owner", NOW, NOW))
                .id();
    }

    private static String uniqueClientId() {
        return "client-" + UUID.randomUUID();
    }
}
