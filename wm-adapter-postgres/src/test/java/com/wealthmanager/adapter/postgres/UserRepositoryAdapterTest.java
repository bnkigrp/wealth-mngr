package com.wealthmanager.adapter.postgres;

import static org.assertj.core.api.Assertions.assertThat;

import com.wealthmanager.domain.User;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class UserRepositoryAdapterTest extends AbstractPostgresAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private UserRepositoryAdapter adapter;

    @Test
    void shouldSaveAndFindById() {
        User user = new User(null, uniqueEmail(), "Alice", NOW, NOW);

        User saved = adapter.save(user);

        assertThat(saved.id()).isNotNull();
        Optional<User> found = adapter.findById(saved.id());
        assertThat(found).contains(saved);
    }

    @Test
    void shouldFindByEmail() {
        String email = uniqueEmail();
        User saved = adapter.save(new User(null, email, "Bob", NOW, NOW));

        Optional<User> found = adapter.findByEmail(email);

        assertThat(found).contains(saved);
    }

    @Test
    void shouldReturnEmptyWhenUserNotFound() {
        assertThat(adapter.findById(-1L)).isEmpty();
        assertThat(adapter.findByEmail(uniqueEmail())).isEmpty();
    }

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }
}
