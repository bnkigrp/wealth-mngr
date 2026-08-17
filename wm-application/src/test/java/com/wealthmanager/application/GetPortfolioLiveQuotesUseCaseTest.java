package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerQuote;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Holding;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.BrokerAccountRepositoryPort;
import com.wealthmanager.ports.BrokerPort;
import com.wealthmanager.ports.HoldingRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
import com.wealthmanager.ports.SecurityRepositoryPort;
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
class GetPortfolioLiveQuotesUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private BrokerAccountRepositoryPort brokerAccountRepositoryPort;

    @Mock
    private HoldingRepositoryPort holdingRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private BrokerPort brokerPort;

    private GetPortfolioLiveQuotesUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetPortfolioLiveQuotesUseCase(
                portfolioRepositoryPort, brokerAccountRepositoryPort, holdingRepositoryPort, securityRepositoryPort, brokerPort);
    }

    @Test
    void shouldThrowWhenPortfolioNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getLiveQuotes(10L, 20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerAccountRepositoryPort, brokerPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotFound() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getLiveQuotes(10L, 20L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(brokerPort);
    }

    @Test
    void shouldThrowWhenBrokerAccountNotConnected() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount notConnected =
                new BrokerAccount(20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(notConnected));

        assertThatThrownBy(() -> useCase.getLiveQuotes(10L, 20L)).isInstanceOf(ConflictException.class);

        verifyNoInteractions(brokerPort);
    }

    @Test
    void shouldReturnLiveQuotesForPortfolioHoldings() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        BrokerAccount connected = new BrokerAccount(
                20L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW, NOW);
        when(brokerAccountRepositoryPort.findById(20L)).thenReturn(Optional.of(connected));

        Money price = new Money(new BigDecimal("100"), "INR");
        Holding holding = new Holding(30L, 10L, 40L, BigDecimal.TEN, price, price, NOW, NOW);
        when(holdingRepositoryPort.findByPortfolioId(10L)).thenReturn(List.of(holding));

        Security infy = new Security(40L, "INE009A01021", "INFY", Exchange.NSE, "Infosys", AssetClass.EQUITY, NOW, NOW);
        when(securityRepositoryPort.findById(40L)).thenReturn(Optional.of(infy));

        BrokerQuote quote = new BrokerQuote("INFY", Exchange.NSE, price, price, NOW);
        when(brokerPort.fetchQuotes("access-token", List.of(infy))).thenReturn(List.of(quote));

        List<BrokerQuote> result = useCase.getLiveQuotes(10L, 20L);

        assertThat(result).containsExactly(quote);
    }
}
