package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerSession;
import com.wealthmanager.ports.BrokerPort;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ZerodhaLoginUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private BrokerPort brokerPort;

    @Mock
    private BrokerAccountService brokerAccountService;

    private ZerodhaLoginUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ZerodhaLoginUseCase(brokerPort, brokerAccountService);
    }

    @Test
    void shouldBuildLoginUrl() {
        when(brokerPort.buildLoginUrl()).thenReturn("https://kite.zerodha.com/connect/login?v=3&api_key=key");

        assertThat(useCase.buildLoginUrl()).isEqualTo("https://kite.zerodha.com/connect/login?v=3&api_key=key");
    }

    @Test
    void shouldCompleteLoginByExchangingTokenAndRecordingSession() {
        BrokerSession session = new BrokerSession("AB1234", "access-token");
        when(brokerPort.exchangeRequestToken("request-token")).thenReturn(session);
        BrokerAccount expected = new BrokerAccount(
                10L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountService.recordBrokerSession(1L, BrokerName.ZERODHA, session)).thenReturn(expected);

        BrokerAccount result = useCase.completeLogin(1L, "request-token");

        assertThat(result).isEqualTo(expected);
    }
}
