package com.wealthmanager.adapter.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.SecurityDtoMapperImpl;
import com.wealthmanager.application.SecurityService;
import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Security;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SecurityController.class)
@Import({GlobalExceptionHandler.class, SecurityDtoMapperImpl.class})
class SecurityControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SecurityService securityService;

    @Test
    void shouldCreateSecurity() throws Exception {
        when(securityService.createSecurity("US0000000001", "TCS", Exchange.NSE, "Tata Consultancy", AssetClass.EQUITY))
                .thenReturn(new Security(1L, "US0000000001", "TCS", Exchange.NSE, "Tata Consultancy", AssetClass.EQUITY, NOW, NOW));

        mockMvc.perform(post("/api/v1/securities")
                        .contentType("application/json")
                        .content(
                                "{\"isin\":\"US0000000001\",\"symbol\":\"TCS\",\"exchange\":\"NSE\","
                                        + "\"name\":\"Tata Consultancy\",\"assetClass\":\"EQUITY\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.isin").value("US0000000001"));
    }

    @Test
    void shouldRejectCreateSecurityWithInvalidIsin() throws Exception {
        mockMvc.perform(post("/api/v1/securities")
                        .contentType("application/json")
                        .content(
                                "{\"isin\":\"TOO-SHORT\",\"symbol\":\"TCS\",\"exchange\":\"NSE\","
                                        + "\"name\":\"Tata Consultancy\",\"assetClass\":\"EQUITY\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldReturnConflictWhenIsinAlreadyTaken() throws Exception {
        when(securityService.createSecurity("US0000000001", "TCS", Exchange.NSE, "Tata Consultancy", AssetClass.EQUITY))
                .thenThrow(new ConflictException("Security already exists with ISIN: US0000000001"));

        mockMvc.perform(post("/api/v1/securities")
                        .contentType("application/json")
                        .content(
                                "{\"isin\":\"US0000000001\",\"symbol\":\"TCS\",\"exchange\":\"NSE\","
                                        + "\"name\":\"Tata Consultancy\",\"assetClass\":\"EQUITY\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldGetSecurityByIsin() throws Exception {
        when(securityService.getSecurityByIsin("US0000000001"))
                .thenReturn(new Security(1L, "US0000000001", "TCS", Exchange.NSE, "Tata Consultancy", AssetClass.EQUITY, NOW, NOW));

        mockMvc.perform(get("/api/v1/securities").param("isin", "US0000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.symbol").value("TCS"));
    }

    @Test
    void shouldReturnNotFoundWhenSecurityMissing() throws Exception {
        when(securityService.getSecurityByIsin("MISSING"))
                .thenThrow(new NotFoundException("Security not found: MISSING"));

        mockMvc.perform(get("/api/v1/securities").param("isin", "MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }
}
