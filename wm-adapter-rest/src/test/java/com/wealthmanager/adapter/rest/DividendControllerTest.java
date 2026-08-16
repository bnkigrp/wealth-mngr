package com.wealthmanager.adapter.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.DividendDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapperImpl;
import com.wealthmanager.application.CalculateDividendTotalsUseCase;
import com.wealthmanager.application.DividendService;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Dividend;
import com.wealthmanager.domain.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(DividendController.class)
@Import({GlobalExceptionHandler.class, DividendDtoMapperImpl.class, MoneyDtoMapperImpl.class})
class DividendControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DividendService dividendService;

    @MockitoBean
    private CalculateDividendTotalsUseCase calculateDividendTotalsUseCase;

    @Test
    void shouldAddDividend() throws Exception {
        Money amount = new Money(new BigDecimal("25.5"), "USD");
        when(dividendService.addDividend(10L, 20L, amount, LocalDate.parse("2026-01-15")))
                .thenReturn(new Dividend(30L, 10L, 20L, amount, LocalDate.parse("2026-01-15"), NOW, NOW));

        mockMvc.perform(post("/api/v1/portfolios/10/dividends")
                        .contentType("application/json")
                        .content(
                                "{\"securityId\":20,\"amount\":{\"amount\":25.5,\"currency\":\"USD\"},"
                                        + "\"paymentDate\":\"2026-01-15\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(30))
                .andExpect(jsonPath("$.data.amount.amount").value(25.5));
    }

    @Test
    void shouldRejectAddDividendWithMissingFields() throws Exception {
        mockMvc.perform(post("/api/v1/portfolios/10/dividends")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldReturnNotFoundWhenAddingDividendForMissingPortfolio() throws Exception {
        Money amount = new Money(new BigDecimal("25.5"), "USD");
        when(dividendService.addDividend(10L, 20L, amount, LocalDate.parse("2026-01-15")))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(post("/api/v1/portfolios/10/dividends")
                        .contentType("application/json")
                        .content(
                                "{\"securityId\":20,\"amount\":{\"amount\":25.5,\"currency\":\"USD\"},"
                                        + "\"paymentDate\":\"2026-01-15\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldListDividends() throws Exception {
        Money amount = new Money(new BigDecimal("25.5"), "USD");
        when(dividendService.listDividends(10L))
                .thenReturn(List.of(new Dividend(30L, 10L, 20L, amount, LocalDate.parse("2026-01-15"), NOW, NOW)));

        mockMvc.perform(get("/api/v1/portfolios/10/dividends"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].id").value(30));
    }

    @Test
    void shouldReturnNotFoundWhenListingDividendsForMissingPortfolio() throws Exception {
        when(dividendService.listDividends(10L)).thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/dividends"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldCalculateDividendTotals() throws Exception {
        when(calculateDividendTotalsUseCase.calculateDividendTotals(10L))
                .thenReturn(Map.of("USD", new BigDecimal("125.50")));

        mockMvc.perform(get("/api/v1/portfolios/10/dividends/total"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.USD").value(125.50));
    }

    @Test
    void shouldReturnNotFoundWhenCalculatingDividendTotalsForMissingPortfolio() throws Exception {
        when(calculateDividendTotalsUseCase.calculateDividendTotals(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/dividends/total"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }
}
