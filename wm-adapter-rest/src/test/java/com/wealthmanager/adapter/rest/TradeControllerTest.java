package com.wealthmanager.adapter.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.TradeDtoMapperImpl;
import com.wealthmanager.application.SyncTradesUseCase;
import com.wealthmanager.application.TradeService;
import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.Trade;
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

@WebMvcTest(TradeController.class)
@Import({GlobalExceptionHandler.class, TradeDtoMapperImpl.class, MoneyDtoMapperImpl.class})
class TradeControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TradeService tradeService;

    @MockitoBean
    private SyncTradesUseCase syncTradesUseCase;

    @Test
    void shouldAddTrade() throws Exception {
        Money price = new Money(new BigDecimal("99.5"), "USD");
        when(tradeService.addTrade(
                        eq(10L), eq(20L), isNull(), eq("trade-1"), eq(TransactionType.BUY), any(), any(), any()))
                .thenReturn(new Trade(30L, null, 10L, 20L, "trade-1", TransactionType.BUY, BigDecimal.TEN, price, NOW,
                        NOW, NOW));

        mockMvc.perform(post("/api/v1/portfolios/10/trades")
                        .contentType("application/json")
                        .content(
                                "{\"securityId\":20,\"brokerTradeId\":\"trade-1\",\"transactionType\":\"BUY\","
                                        + "\"quantity\":10,\"price\":{\"amount\":99.5,\"currency\":\"USD\"},"
                                        + "\"tradedAt\":\"2026-01-15T09:00:00Z\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(30))
                .andExpect(jsonPath("$.data.brokerTradeId").value("trade-1"));
    }

    @Test
    void shouldRejectAddTradeWithMissingFields() throws Exception {
        mockMvc.perform(post("/api/v1/portfolios/10/trades")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldListTrades() throws Exception {
        Money price = new Money(new BigDecimal("99.5"), "USD");
        when(tradeService.listTrades(10L))
                .thenReturn(List.of(new Trade(30L, null, 10L, 20L, "trade-1", TransactionType.BUY, BigDecimal.TEN,
                        price, NOW, NOW, NOW)));

        mockMvc.perform(get("/api/v1/portfolios/10/trades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].brokerTradeId").value("trade-1"));
    }

    @Test
    void shouldReturnNotFoundWhenListingTradesForMissingPortfolio() throws Exception {
        when(tradeService.listTrades(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/trades"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldSyncTrades() throws Exception {
        Money price = new Money(new BigDecimal("99.5"), "USD");
        when(syncTradesUseCase.syncTrades(10L, 20L))
                .thenReturn(List.of(new Trade(30L, null, 10L, 20L, "trade-1", TransactionType.BUY, BigDecimal.TEN,
                        price, NOW, NOW, NOW)));

        mockMvc.perform(post("/api/v1/portfolios/10/trades/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].brokerTradeId").value("trade-1"));
    }

    @Test
    void shouldReturnConflictWhenSyncingTradesForDisconnectedBrokerAccount() throws Exception {
        when(syncTradesUseCase.syncTrades(10L, 20L))
                .thenThrow(new ConflictException("Broker account is not connected: 20"));

        mockMvc.perform(post("/api/v1/portfolios/10/trades/sync")
                        .contentType("application/json")
                        .content("{\"brokerAccountId\":20}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }
}
