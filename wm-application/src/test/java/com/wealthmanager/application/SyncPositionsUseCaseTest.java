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
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerPosition;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Position;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PositionRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.math.BigDecimal;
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
class SyncPositionsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    @Mock
    private PositionRepositoryPort positionRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private BrokerPort brokerPort;

    private SyncPositionsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new SyncPositionsUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                positionRepositoryPort,
                securityRepositoryPort,
                brokerPort,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.syncPositions(10L, 20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerAccountRepositoryPort, brokerPort, positionRepositoryPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotConnected() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount notConnected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(notConnected));

        assertThatThrownBy(() -> useCase.syncPositions(10L, 20L)).isInstanceOf(ConflictException.class);

        verifyNoInteractions(brokerPort, positionRepositoryPort);
    }

    @Test
    void shouldSkipPositionWhenSecurityUnknown() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money price = new Money(new BigDecimal("100"), "INR");
        BrokerPosition brokerPosition =
                new BrokerPosition("UNKNOWN", Exchange.NSE, PositionType.NET, new BigDecimal("5"), price, price);
        when(brokerPort.fetchPositions("access-token")).thenReturn(List.of(brokerPosition));
        when(positionRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());
        when(securityRepositoryPort.findByExchangeAndSymbol(Exchange.NSE, "UNKNOWN")).thenReturn(Optional.empty());

        List<Position> result = useCase.syncPositions(10L, 20L);

        assertThat(result).isEmpty();
        verify(positionRepositoryPort, never()).save(any());
    }

    @Test
    void shouldCreateNewPositionWhenSecurityKnownAndNoneExists() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money price = new Money(new BigDecimal("1500.5"), "INR");
        BrokerPosition brokerPosition =
                new BrokerPosition("INFY", Exchange.NSE, PositionType.NET, new BigDecimal("10"), price, price);
        when(brokerPort.fetchPositions("access-token")).thenReturn(List.of(brokerPosition));
        when(positionRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
        when(securityRepositoryPort.findByExchangeAndSymbol(Exchange.NSE, "INFY")).thenReturn(Optional.of(security));

        Position saved = new Position(40L, 10L, 30L, PositionType.NET, new BigDecimal("10"), price, price, NOW, NOW);
        when(positionRepositoryPort.save(any())).thenReturn(saved);

        List<Position> result = useCase.syncPositions(10L, 20L);

        assertThat(result).containsExactly(saved);
    }

    @Test
    void shouldUpdateExistingPositionWhenAlreadyTracked() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money newPrice = new Money(new BigDecimal("1600"), "INR");
        BrokerPosition brokerPosition =
                new BrokerPosition("INFY", Exchange.NSE, PositionType.NET, new BigDecimal("15"), newPrice, newPrice);
        when(brokerPort.fetchPositions("access-token")).thenReturn(List.of(brokerPosition));

        Money oldPrice = new Money(new BigDecimal("1500.5"), "INR");
        Instant earlier = Instant.parse("2026-01-01T00:00:00Z");
        Position existingPosition =
                new Position(40L, 10L, 30L, PositionType.NET, new BigDecimal("10"), oldPrice, oldPrice, earlier, earlier);
        when(positionRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(existingPosition));

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
        when(securityRepositoryPort.findByExchangeAndSymbol(Exchange.NSE, "INFY")).thenReturn(Optional.of(security));

        Position updated =
                new Position(40L, 10L, 30L, PositionType.NET, new BigDecimal("15"), newPrice, newPrice, earlier, NOW);
        when(positionRepositoryPort.save(updated)).thenReturn(updated);

        List<Position> result = useCase.syncPositions(10L, 20L);

        assertThat(result).containsExactly(updated);
    }
}
