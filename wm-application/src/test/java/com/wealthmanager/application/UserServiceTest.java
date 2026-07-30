package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.User;
import com.wealthmanager.ports.UserRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private UserRepositoryPort userRepositoryPort;

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(userRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldCreateUserWhenEmailNotTaken() {
        when(userRepositoryPort.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        User expected = new User(1L, "alice@example.com", "Alice", NOW, NOW);
        when(userRepositoryPort.save(new User(null, "alice@example.com", "Alice", NOW, NOW))).thenReturn(expected);

        User result = service.createUser("alice@example.com", "Alice");

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenEmailAlreadyTaken() {
        when(userRepositoryPort.findByEmail("alice@example.com"))
                .thenReturn(Optional.of(new User(1L, "alice@example.com", "Alice", NOW, NOW)));

        assertThatThrownBy(() -> service.createUser("alice@example.com", "Alice"))
                .isInstanceOf(ConflictException.class);

        verify(userRepositoryPort, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void shouldGetUserByEmail() {
        User user = new User(1L, "alice@example.com", "Alice", NOW, NOW);
        when(userRepositoryPort.findByEmail("alice@example.com")).thenReturn(Optional.of(user));

        assertThat(service.getUserByEmail("alice@example.com")).isEqualTo(user);
    }

    @Test
    void shouldThrowWhenUserNotFoundByEmail() {
        when(userRepositoryPort.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserByEmail("missing@example.com"))
                .isInstanceOf(NotFoundException.class);
    }
}
