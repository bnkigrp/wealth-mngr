package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerFunds;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.Money;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetBrokerFundsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    @Mock
    private BrokerPort brokerPort;

    private GetBrokerFundsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetBrokerFundsUseCase(brokerAccountRepositoryPort, brokerPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotFound() {
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getFunds(20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotConnected() {
        BrokerAccount notConnected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(notConnected));

        assertThatThrownBy(() -> useCase.getFunds(20L)).isInstanceOf(ConflictException.class);

        verifyNoInteractions(brokerPort);
    }

    @Test
    void shouldReturnFundsWhenConnected() {
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money net = new Money(new BigDecimal("100000.50"), "INR");
        BrokerFunds funds = new BrokerFunds("equity", net, net, new Money(BigDecimal.ZERO, "INR"));
        when(brokerPort.fetchFunds("access-token")).thenReturn(List.of(funds));

        List<BrokerFunds> result = useCase.getFunds(20L);

        assertThat(result).containsExactly(funds);
    }
}
