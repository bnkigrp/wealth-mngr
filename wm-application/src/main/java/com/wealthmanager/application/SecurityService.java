package com.wealthmanager.application;

import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.AssetClass;
import com.wealthmanager.domain.Exchange;
import com.wealthmanager.domain.Security;
import com.wealthmanager.ports.SecurityRepositoryPort;
import java.time.Clock;
import java.time.Instant;

public class SecurityService {

    private final SecurityRepositoryPort securityRepositoryPort;
    private final Clock clock;

    public SecurityService(SecurityRepositoryPort securityRepositoryPort, Clock clock) {
        this.securityRepositoryPort = securityRepositoryPort;
        this.clock = clock;
    }

    public Security createSecurity(String isin, String symbol, Exchange exchange, String name, AssetClass assetClass) {
        if (securityRepositoryPort.findByIsin(isin).isPresent()) {
            throw new ConflictException("Security already exists with ISIN: " + isin);
        }

        Instant now = clock.instant();
        return securityRepositoryPort.save(new Security(null, isin, symbol, exchange, name, assetClass, now, now));
    }

    public Security getSecurityByIsin(String isin) {
        return securityRepositoryPort
                .findByIsin(isin)
                .orElseThrow(() -> new NotFoundException("Security not found: " + isin));
    }

    public Security getOrCreateSecurity(String isin, String symbol, Exchange exchange, String name, AssetClass assetClass) {
        return securityRepositoryPort.findByIsin(isin).orElseGet(() -> {
            Instant now = clock.instant();
            return securityRepositoryPort.save(new Security(null, isin, symbol, exchange, name, assetClass, now, now));
        });
    }
}
