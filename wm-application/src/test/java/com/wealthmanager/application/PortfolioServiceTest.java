package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Position;
import com.wealthmanager.domain.PositionType;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.User;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.PositionRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import com.wealthmanager.ports.UserRepositoryPort;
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
class PortfolioServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private HoldingRepositoryPort holdingRepositoryPort;

    @Mock
    private PositionRepositoryPort positionRepositoryPort;

    private PortfolioService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new PortfolioService(
                userRepositoryPort, portfolioRepositoryPort, securityRepositoryPort, holdingRepositoryPort,
                positionRepositoryPort, clock);
    }

    @Test
    void shouldCreatePortfolioWhenUserExists() {
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(new User(1L, "a@example.com", "Alice", NOW, NOW)));
        Portfolio expected = new Portfolio(10L, 1L, "Retirement", NOW, NOW);
        when(portfolioRepositoryPort.save(new Portfolio(null, 1L, "Retirement", NOW, NOW))).thenReturn(expected);

        Portfolio result = service.createPortfolio(1L, "Retirement");

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenCreatingPortfolioForMissingUser() {
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createPortfolio(1L, "Retirement"))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(portfolioRepositoryPort);
    }

    @Test
    void shouldListPortfoliosForUser() {
        List<Portfolio> portfolios = List.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW));
        when(portfolioRepositoryPort.findByUserId(1L)).thenReturn(portfolios);

        assertThat(service.listPortfolios(1L)).isEqualTo(portfolios);
    }

    @Test
    void shouldAddHoldingWhenPortfolioAndSecurityExist() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L))
                .thenReturn(Optional.of(new Security(20L, "US0000000001", "TCS", com.wealthmanager.domain.Exchange.NSE, "Tata", AssetClass.EQUITY, NOW, NOW)));
        Money averagePrice = new Money(new BigDecimal("100"), "USD");
        Money lastPrice = new Money(new BigDecimal("110"), "USD");
        Holding expected = new Holding(30L, 10L, 20L, BigDecimal.TEN, averagePrice, lastPrice, NOW, NOW);
        when(holdingRepositoryPort.save(any())).thenReturn(expected);

        Holding result = service.addHolding(10L, 20L, BigDecimal.TEN, averagePrice, lastPrice);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenAddingHoldingToMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());
        Money price = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addHolding(10L, 20L, BigDecimal.ONE, price, price))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(securityRepositoryPort, holdingRepositoryPort);
    }

    @Test
    void shouldThrowWhenAddingHoldingForMissingSecurity() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L)).thenReturn(Optional.empty());
        Money price = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addHolding(10L, 20L, BigDecimal.ONE, price, price))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(holdingRepositoryPort);
    }

    @Test
    void shouldAddPositionWhenPortfolioAndSecurityExist() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L))
                .thenReturn(Optional.of(new Security(20L, "US0000000001", "TCS", com.wealthmanager.domain.Exchange.NSE, "Tata", AssetClass.EQUITY, NOW, NOW)));
        Money averagePrice = new Money(new BigDecimal("100"), "USD");
        Money lastPrice = new Money(new BigDecimal("110"), "USD");
        Position expected =
                new Position(40L, 10L, 20L, PositionType.NET, BigDecimal.TEN, averagePrice, lastPrice, NOW, NOW);
        when(positionRepositoryPort.save(any())).thenReturn(expected);

        Position result = service.addPosition(10L, 20L, PositionType.NET, BigDecimal.TEN, averagePrice, lastPrice);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldListHoldingsForPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Money price = new Money(BigDecimal.TEN, "USD");
        List<Holding> holdings = List.of(new Holding(30L, 10L, 20L, BigDecimal.ONE, price, price, NOW, NOW));
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(holdings);

        assertThat(service.listHoldings(10L)).isEqualTo(holdings);
    }

    @Test
    void shouldThrowWhenListingHoldingsForMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listHoldings(10L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(holdingRepositoryPort);
    }

    @Test
    void shouldListPositionsForPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Money price = new Money(BigDecimal.TEN, "USD");
        List<Position> positions =
                List.of(new Position(40L, 10L, 20L, PositionType.NET, BigDecimal.ONE, price, price, NOW, NOW));
        when(positionRepositoryPort.findByPortfolioId(10L)).thenReturn(positions);

        assertThat(service.listPositions(10L)).isEqualTo(positions);
    }

    @Test
    void shouldThrowWhenListingPositionsForMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listPositions(10L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(positionRepositoryPort);
    }
}
