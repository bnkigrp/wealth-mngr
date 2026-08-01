package com.wealthmanager.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SecurityServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Mock
    private SecurityRepositoryPort securityRepositoryPort;

    private SecurityService service;

    @BeforeEach
    void setUp() {
        service = new SecurityService(securityRepositoryPort, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldCreateSecurityWhenIsinNotTaken() {
        when(securityRepositoryPort.findByIsin("US0000000001")).thenReturn(Optional.empty());
        Security expected = new Security(1L, "US0000000001", "TCS", Exchange.NSE, "Tata Consultancy", NOW, NOW);
        when(securityRepositoryPort.save(new Security(null, "US0000000001", "TCS", Exchange.NSE, "Tata Consultancy", NOW, NOW)))
                .thenReturn(expected);

        Security result = service.createSecurity("US0000000001", "TCS", Exchange.NSE, "Tata Consultancy");

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void shouldThrowWhenIsinAlreadyTaken() {
        when(securityRepositoryPort.findByIsin("US0000000001"))
                .thenReturn(Optional.of(new Security(1L, "US0000000001", "TCS", Exchange.NSE, "Tata", NOW, NOW)));

        assertThatThrownBy(() -> service.createSecurity("US0000000001", "TCS", Exchange.NSE, "Tata Consultancy"))
                .isInstanceOf(ConflictException.class);

        verify(securityRepositoryPort, never()).save(ArgumentMatchers.any());
    }

    @Test
    void shouldGetSecurityByIsin() {
        Security security = new Security(1L, "US0000000001", "TCS", Exchange.NSE, "Tata", NOW, NOW);
        when(securityRepositoryPort.findByIsin("US0000000001")).thenReturn(Optional.of(security));

        assertThat(service.getSecurityByIsin("US0000000001")).isEqualTo(security);
    }

    @Test
    void shouldThrowWhenSecurityNotFoundByIsin() {
        when(securityRepositoryPort.findByIsin("MISSING")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getSecurityByIsin("MISSING")).isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldReturnExistingSecurityWhenGetOrCreateFindsOne() {
        Security security = new Security(1L, "US0000000001", "TCS", Exchange.NSE, "Tata", NOW, NOW);
        when(securityRepositoryPort.findByIsin("US0000000001")).thenReturn(Optional.of(security));

        Security result = service.getOrCreateSecurity("US0000000001", "TCS", Exchange.NSE, "Tata");

        assertThat(result).isEqualTo(security);
        verify(securityRepositoryPort, never()).save(ArgumentMatchers.any());
    }

    @Test
    void shouldCreateSecurityWhenGetOrCreateFindsNone() {
        when(securityRepositoryPort.findByIsin("US0000000001")).thenReturn(Optional.empty());
        Security expected = new Security(1L, "US0000000001", "TCS", Exchange.NSE, "Tata", NOW, NOW);
        when(securityRepositoryPort.save(new Security(null, "US0000000001", "TCS", Exchange.NSE, "Tata", NOW, NOW)))
                .thenReturn(expected);

        Security result = service.getOrCreateSecurity("US0000000001", "TCS", Exchange.NSE, "Tata");

        assertThat(result).isEqualTo(expected);
    }
}
