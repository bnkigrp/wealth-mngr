package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerProfile;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetBrokerProfileUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    @Mock
    private BrokerPort brokerPort;

    private GetBrokerProfileUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetBrokerProfileUseCase(brokerAccountRepositoryPort, brokerPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotFound() {
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getProfile(20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotConnected() {
        BrokerAccount notConnected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(notConnected));

        assertThatThrownBy(() -> useCase.getProfile(20L)).isInstanceOf(ConflictException.class);

        verifyNoInteractions(brokerPort);
    }

    @Test
    void shouldReturnProfileWhenConnected() {
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        BrokerProfile profile = new BrokerProfile("AB1234", "John Doe", "john@example.com");
        when(brokerPort.fetchProfile("access-token")).thenReturn(profile);

        BrokerProfile result = useCase.getProfile(20L);

        assertThat(result).isEqualTo(profile);
    }
}
