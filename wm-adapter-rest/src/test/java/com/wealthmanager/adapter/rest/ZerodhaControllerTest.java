package com.wealthmanager.adapter.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.BrokerAccountDtoMapperImpl;
import com.wealthmanager.application.ZerodhaLoginUseCase;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.BrokerAccount;
import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ZerodhaController.class)
@Import({GlobalExceptionHandler.class, BrokerAccountDtoMapperImpl.class})
class ZerodhaControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ZerodhaLoginUseCase zerodhaLoginUseCase;

    @Test
    void shouldReturnLoginUrl() throws Exception {
        when(zerodhaLoginUseCase.buildLoginUrl())
                .thenReturn("https://kite.zerodha.com/connect/login?v=3&api_key=test-key");

        mockMvc.perform(get("/api/v1/zerodha/login-url"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.loginUrl")
                        .value("https://kite.zerodha.com/connect/login?v=3&api_key=test-key"));
    }

    @Test
    void shouldCompleteLogin() throws Exception {
        when(zerodhaLoginUseCase.completeLogin(1L, "request-token"))
                .thenReturn(new BrokerAccount(
                        10L, 1L, BrokerName.ZERODHA, "AB1234", BrokerAccountStatus.ACTIVE, "access-token", NOW, NOW,
                        NOW));

        mockMvc.perform(post("/api/v1/zerodha/session")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"requestToken\":\"request-token\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.clientId").value("AB1234"))
                .andExpect(jsonPath("$.data.accessToken").doesNotExist());
    }

    @Test
    void shouldRejectCompleteLoginWithMissingFields() throws Exception {
        mockMvc.perform(post("/api/v1/zerodha/session")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldReturnNotFoundWhenUserMissing() throws Exception {
        when(zerodhaLoginUseCase.completeLogin(1L, "request-token"))
                .thenThrow(new NotFoundException("User not found: 1"));

        mockMvc.perform(post("/api/v1/zerodha/session")
                        .contentType("application/json")
                        .content("{\"userId\":1,\"requestToken\":\"request-token\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }
}
