package com.wealthmanager.adapter.rest;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.BrokerAccountDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.BrokerFundsDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.BrokerProfileDtoMapperImpl;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapperImpl;
import com.wealthmanager.application.BrokerAccountService;
import com.wealthmanager.application.GetBrokerFundsUseCase;
import com.wealthmanager.application.GetBrokerProfileUseCase;
import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerFunds;
import com.wealthmanager.domain.BrokerName;
import com.wealthmanager.domain.BrokerProfile;
import com.wealthmanager.domain.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BrokerAccountController.class)
@Import({
    GlobalExceptionHandler.class,
    BrokerAccountDtoMapperImpl.class,
    BrokerFundsDtoMapperImpl.class,
    BrokerProfileDtoMapperImpl.class,
    MoneyDtoMapperImpl.class
})
class BrokerAccountControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BrokerAccountService brokerAccountService;

    @MockitoBean
    private GetBrokerFundsUseCase getBrokerFundsUseCase;

    @MockitoBean
    private GetBrokerProfileUseCase getBrokerProfileUseCase;

    @Test
    void shouldConnectBrokerAccount() throws Exception {
        when(brokerAccountService.connectBrokerAccount(1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE))
                .thenReturn(new BrokerAccount(10L, 1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW));

        mockMvc.perform(post("/api/v1/broker-accounts")
                        .contentType("application/json")
                        .content(
                                "{\"userId\":1,\"broker\":\"ZERODHA\",\"clientId\":\"client-1\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.clientId").value("client-1"));
    }

    @Test
    void shouldRejectConnectBrokerAccountWithMissingFields() throws Exception {
        mockMvc.perform(post("/api/v1/broker-accounts")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldReturnNotFoundWhenUserMissing() throws Exception {
        when(brokerAccountService.connectBrokerAccount(1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE))
                .thenThrow(new NotFoundException("User not found: 1"));

        mockMvc.perform(post("/api/v1/broker-accounts")
                        .contentType("application/json")
                        .content(
                                "{\"userId\":1,\"broker\":\"ZERODHA\",\"clientId\":\"client-1\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldReturnConflictWhenAlreadyConnected() throws Exception {
        when(brokerAccountService.connectBrokerAccount(1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE))
                .thenThrow(new ConflictException("Broker account already exists for ZERODHA/client-1"));

        mockMvc.perform(post("/api/v1/broker-accounts")
                        .contentType("application/json")
                        .content(
                                "{\"userId\":1,\"broker\":\"ZERODHA\",\"clientId\":\"client-1\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldListBrokerAccounts() throws Exception {
        when(brokerAccountService.listBrokerAccounts(1L))
                .thenReturn(List.of(new BrokerAccount(10L, 1L, BrokerName.ZERODHA, "client-1", BrokerAccountStatus.ACTIVE, null, NOW, NOW, NOW)));

        mockMvc.perform(get("/api/v1/broker-accounts").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].broker").value("ZERODHA"));
    }

    @Test
    void shouldGetFunds() throws Exception {
        Money net = new Money(new BigDecimal("100000.50"), "INR");
        Money availableCash = new Money(new BigDecimal("100000.50"), "INR");
        Money utilisedDebits = new Money(BigDecimal.ZERO, "INR");
        when(getBrokerFundsUseCase.getFunds(10L))
                .thenReturn(List.of(new BrokerFunds("equity", net, availableCash, utilisedDebits)));

        mockMvc.perform(get("/api/v1/broker-accounts/10/funds"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].segment").value("equity"))
                .andExpect(jsonPath("$.data[0].net.amount").value(100000.50));
    }

    @Test
    void shouldReturnConflictWhenGettingFundsForDisconnectedBrokerAccount() throws Exception {
        when(getBrokerFundsUseCase.getFunds(10L))
                .thenThrow(new ConflictException("Broker account is not connected: 10"));

        mockMvc.perform(get("/api/v1/broker-accounts/10/funds"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldReturnNotFoundWhenGettingFundsForMissingBrokerAccount() throws Exception {
        when(getBrokerFundsUseCase.getFunds(10L)).thenThrow(new NotFoundException("Broker account not found: 10"));

        mockMvc.perform(get("/api/v1/broker-accounts/10/funds"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldGetProfile() throws Exception {
        when(getBrokerProfileUseCase.getProfile(10L))
                .thenReturn(new BrokerProfile("AB1234", "John Doe", "john@example.com"));

        mockMvc.perform(get("/api/v1/broker-accounts/10/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.brokerClientId").value("AB1234"))
                .andExpect(jsonPath("$.data.userName").value("John Doe"))
                .andExpect(jsonPath("$.data.email").value("john@example.com"));
    }

    @Test
    void shouldReturnConflictWhenGettingProfileForDisconnectedBrokerAccount() throws Exception {
        when(getBrokerProfileUseCase.getProfile(10L))
                .thenThrow(new ConflictException("Broker account is not connected: 10"));

        mockMvc.perform(get("/api/v1/broker-accounts/10/profile"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldReturnNotFoundWhenGettingProfileForMissingBrokerAccount() throws Exception {
        when(getBrokerProfileUseCase.getProfile(10L)).thenThrow(new NotFoundException("Broker account not found: 10"));

        mockMvc.perform(get("/api/v1/broker-accounts/10/profile"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }
}
