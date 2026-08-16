package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.Portfolio;
import com.wealthmanager.domain.Security;
import com.wealthmanager.domain.TransactionType;
import com.wealthmanager.ports.OrderRepositoryPort;
import com.wealthmanager.ports.PortfolioRepositoryPort;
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
class OrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private PortfolioRepositoryPort portfolioRepositoryPort;

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    @Mock
    private OrderRepositoryPort orderRepositoryPort;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(
                portfolioRepositoryPort, securityRepositoryPort, orderRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldAddOrderWhenPortfolioAndSecurityExist() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L))
                .thenReturn(Optional.of(new Security(20L, "US0000000001", "TCS", Exchange.NSE, "Tata", AssetClass.EQUITY, NOW, NOW)));
        Money price = new Money(new BigDecimal("100"), "USD");
        Order expected = new Order(
                30L, 10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.TEN, price,
                OrderStatus.OPEN, NOW, NOW, NOW);
        when(orderRepositoryPort.save(any())).thenReturn(expected);

        Order result = service.addOrder(
                10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.TEN, price, OrderStatus.OPEN,
                NOW);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenAddingOrderToMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());
        Money price = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addOrder(
                        10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.ONE, price,
                        OrderStatus.OPEN, NOW))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(securityRepositoryPort, orderRepositoryPort);
    }

    @Test
    void shouldThrowWhenAddingOrderForMissingSecurity() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        when(securityRepositoryPort.findById(20L)).thenReturn(Optional.empty());
        Money price = new Money(BigDecimal.TEN, "USD");

        assertThatThrownBy(() -> service.addOrder(
                        10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.ONE, price,
                        OrderStatus.OPEN, NOW))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(orderRepositoryPort);
    }

    @Test
    void shouldListOrdersForPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.of(new Portfolio(10L, 1L, "Retirement", NOW, NOW)));
        Money price = new Money(BigDecimal.TEN, "USD");
        List<Order> orders = List.of(new Order(
                30L, 10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.ONE, price,
                OrderStatus.OPEN, NOW, NOW, NOW));
        when(orderRepositoryPort.findByPortfolioId(10L)).thenReturn(orders);

        assertThat(service.listOrders(10L)).isEqualTo(orders);
    }

    @Test
    void shouldThrowWhenListingOrdersForMissingPortfolio() {
        when(portfolioRepositoryPort.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listOrders(10L)).isInstanceOf(NotFoundException.class);

        verifyNoInteractions(orderRepositoryPort);
    }
}
