package com.wealthmanager.adapter.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.OrderDtoMapperImpl;
import com.wealthmanager.application.OrderService;
import com.wealthmanager.application.SyncOrdersUseCase;
import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Order;
import com.wealthmanager.domain.OrderStatus;
import com.wealthmanager.domain.OrderType;
import com.wealthmanager.domain.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
@Import({GlobalExceptionHandler.class, OrderDtoMapperImpl.class, MoneyDtoMapperImpl.class})
class OrderControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private SyncOrdersUseCase syncOrdersUseCase;

    @Test
    void shouldAddOrder() throws Exception {
        Money price = new Money(new BigDecimal("99.5"), "USD");
        when(orderService.addOrder(
                        eq(10L), eq(20L), eq("order-1"), eq(TransactionType.BUY), eq(OrderType.LIMIT), any(), any(),
                        eq(OrderStatus.OPEN), any()))
                .thenReturn(new Order(
                        30L, 10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.TEN, price,
                        OrderStatus.OPEN, NOW, NOW, NOW));

        mockMvc.perform(post("/api/v1/portfolios/10/orders")
                        .contentType("application/json")
                        .content(
                                "{\"securityId\":20,\"brokerOrderId\":\"order-1\",\"transactionType\":\"BUY\","
                                        + "\"orderType\":\"LIMIT\",\"quantity\":10,"
                                        + "\"price\":{\"amount\":99.5,\"currency\":\"USD\"},\"status\":\"OPEN\","
                                        + "\"placedAt\":\"2026-01-15T09:00:00Z\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(30))
                .andExpect(jsonPath("$.data.brokerOrderId").value("order-1"));
    }

    @Test
    void shouldRejectAddOrderWithMissingFields() throws Exception {
        mockMvc.perform(post("/api/v1/portfolios/10/orders")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldListOrders() throws Exception {
        Money price = new Money(new BigDecimal("99.5"), "USD");
        when(orderService.listOrders(10L))
                .thenReturn(List.of(new Order(
                        30L, 10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.TEN, price,
                        OrderStatus.OPEN, NOW, NOW, NOW)));

        mockMvc.perform(get("/api/v1/portfolios/10/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].status").value("OPEN"));
    }

    @Test
    void shouldReturnNotFoundWhenListingOrdersForMissingPortfolio() throws Exception {
        when(orderService.listOrders(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/orders"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldSyncOrders() throws Exception {
        Money price = new Money(new BigDecimal("99.5"), "USD");
        when(syncOrdersUseCase.syncOrders(10L, 20L))
                .thenReturn(List.of(new Order(
                        30L, 10L, 20L, "order-1", TransactionType.BUY, OrderType.LIMIT, BigDecimal.TEN, price,
                        OrderStatus.COMPLETE, NOW, NOW, NOW)));

        mockMvc.perform(post("/api/v1/portfolios/10/orders/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].status").value("COMPLETE"));
    }

    @Test
    void shouldReturnConflictWhenSyncingOrdersForDisconnectedBrokerAccount() throws Exception {
        when(syncOrdersUseCase.syncOrders(10L, 20L))
                .thenThrow(new ConflictException("Broker account is not connected: 20"));

        mockMvc.perform(post("/api/v1/portfolios/10/orders/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }
}
