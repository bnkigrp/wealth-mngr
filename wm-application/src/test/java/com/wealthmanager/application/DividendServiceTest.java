package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.DividendRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DividendServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private DividendRepositoryPort dividendRepositoryPort;

    private DividendService service;

    @BeforeEach
    void setUp() {
        service = new DividendService(
                portfolioRepositoryPort, securityRepositoryPort, dividendRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldAddDividendWhenPortfolioAndSecurityExist() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L))
                .thenReturn(Optional.of(new Security(20L, "US0000000001", "TCS", Exchange.NSE, "Tata", AssetClass.EQUITY, NOW, NOW)));
        Money amount = new Money(new BigDecimal("25.50"), "USD");
        Dividend expected = new Dividend(30L, 10L, 20L, amount, LocalDate.parse("2026-01-15"), NOW, NOW);
        when(dividendRepositoryPort.save(any())).thenReturn(expected);

        Dividend result = service.addDividend(10L, 20L, amount, LocalDate.parse("2026-01-15"));

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenAddingDividendToMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());
        Money amount = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addDividend(10L, 20L, amount, LocalDate.parse("2026-01-15")))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(securityRepositoryPort, dividendRepositoryPort);
    }

    @Test
    void shouldThrowWhenAddingDividendForMissingSecurity() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L)).thenReturn(Optional.empty());
        Money amount = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addDividend(10L, 20L, amount, LocalDate.parse("2026-01-15")))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(dividendRepositoryPort);
    }

    @Test
    void shouldListDividendsForPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Money amount = new Money(BigDecimal.TEN, "USD");
        List<Dividend> dividends = List.of(new Dividend(30L, 10L, 20L, amount, LocalDate.parse("2026-01-15"), NOW, NOW));
        when(dividendRepositoryPort.findByPortfolioId(10L)).thenReturn(dividends);

        assertThat(service.listDividends(10L)).isEqualTo(dividends);
    }

    @Test
    void shouldThrowWhenListingDividendsForMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listDividends(10L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(dividendRepositoryPort);
    }
}
