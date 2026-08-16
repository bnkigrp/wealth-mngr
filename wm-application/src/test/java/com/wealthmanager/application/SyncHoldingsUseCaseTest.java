package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerHolding;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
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
class SyncHoldingsUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    @Mock
    private HoldingRepositoryPort holdingRepositoryPort;

    @Mock
    private SecurityService securityService;

    @Mock
    private BrokerPort brokerPort;

    private SyncHoldingsUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new SyncHoldingsUseCase(
                portfolioRepositoryPort,
                brokerAccountRepositoryPort,
                holdingRepositoryPort,
                securityService,
                brokerPort,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.syncHoldings(10L, 20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerAccountRepositoryPort, brokerPort, holdingRepositoryPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.syncHoldings(10L, 20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerPort, holdingRepositoryPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotConnected() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount notConnected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(notConnected));

        assertThatThrownBy(() -> useCase.syncHoldings(10L, 20L)).isInstanceOf(ConflictException.class);

        verifyNoInteractions(brokerPort, holdingRepositoryPort);
    }

    @Test
    void shouldCreateNewHoldingWhenNoneExistsForSecurity() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money price = new Money(new BigDecimal("1500.5"), "INR");
        BrokerHolding brokerHolding =
                new BrokerHolding("INE009A01021", "INFY", Exchange.NSE, new BigDecimal("10"), price, price);
        when(brokerPort.fetchHoldings("access-token")).thenReturn(List.of(brokerHolding));
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of());

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "INFY", AssetClass.EQUITY, NOW, NOW);
        when(securityService.getOrCreateSecurity("INE009A01021", "INFY", Exchange.NSE, "INFY", AssetClass.EQUITY)).thenReturn(security);

        Holding saved = new Holding(40L, 10L, 30L, new BigDecimal("10"), price, price, NOW, NOW);
        when(holdingRepositoryPort.save(any())).thenReturn(saved);

        List<Holding> result = useCase.syncHoldings(10L, 20L);

        assertThat(result).containsExactly(saved);
    }

    @Test
    void shouldUpdateExistingHoldingWhenSecurityAlreadyHeld() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money newPrice = new Money(new BigDecimal("1600"), "INR");
        BrokerHolding brokerHolding =
                new BrokerHolding("INE009A01021", "INFY", Exchange.NSE, new BigDecimal("15"), newPrice, newPrice);
        when(brokerPort.fetchHoldings("access-token")).thenReturn(List.of(brokerHolding));

        Money oldPrice = new Money(new BigDecimal("1500.5"), "INR");
        Instant earlier = Instant.parse("2026-01-01T00:00:00Z");
        Holding existingHolding = new Holding(40L, 10L, 30L, new BigDecimal("10"), oldPrice, oldPrice, earlier, earlier);
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(existingHolding));

        Security security = new Security(30L, "INE009A01021", "INFY", Exchange.NSE, "INFY", AssetClass.EQUITY, NOW, NOW);
        when(securityService.getOrCreateSecurity("INE009A01021", "INFY", Exchange.NSE, "INFY", AssetClass.EQUITY)).thenReturn(security);

        Holding updated = new Holding(40L, 10L, 30L, new BigDecimal("15"), newPrice, newPrice, earlier, NOW);
        when(holdingRepositoryPort.save(updated)).thenReturn(updated);

        List<Holding> result = useCase.syncHoldings(10L, 20L);

        assertThat(result).containsExactly(updated);
    }
}
