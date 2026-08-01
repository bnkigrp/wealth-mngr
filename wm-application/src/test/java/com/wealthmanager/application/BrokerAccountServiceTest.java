package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.User;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.UserRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BrokerAccountServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    private BrokerAccountService service;

    @BeforeEach
    void setUp() {
        service = new BrokerAccountService(userRepositoryPort, brokerAccountRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldConnectBrokerAccountWhenUserExistsAndNotAlreadyConnected() {
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(new User(1L, "a@example.com", "Alice", NOW, NOW)));
        when(brokerAccountRepositoryPort.findByBrokerAndClientId(BrokerName.ZERODHA, "client-1"))
                .thenReturn(Optional.empty());
        BrokerAccount expected =
                new BrokerAccount(10L, 1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.save(any())).thenReturn(expected);

        BrokerAccount result =
                service.connectBrokerAccount(1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenConnectingBrokerAccountForMissingUser() {
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.connectBrokerAccount(1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerAccountRepositoryPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountAlreadyConnected() {
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(new User(1L, "a@example.com", "Alice", NOW, NOW)));
        when(brokerAccountRepositoryPort.findByBrokerAndClientId(BrokerName.ZERODHA, "client-1"))
                .thenReturn(Optional.of(
                        new BrokerAccount(10L, 1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW)));

        assertThatThrownBy(() -> service.connectBrokerAccount(1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE))
                .isInstanceOf(ConflictException.class);

        verify(brokerAccountRepositoryPort, never()).save(any());
    }

    @Test
    void shouldListBrokerAccountsForUser() {
        List<BrokerAccount> accounts =
                List.of(new BrokerAccount(10L, 1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW));
        when(brokerAccountRepositoryPort.findByUserId(1L)).thenReturn(accounts);

        assertThat(service.listBrokerAccounts(1L)).isEqualTo(accounts);
    }
}
