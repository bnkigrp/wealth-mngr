package com.wealthmanager.domain;

import java.time.Instant;

public record BrokerAccount(
        Long id,
        Long userId,
        BrokerName broker,
        String clientId,
        BrokerAccountStatus status,
        String accessToken,
        Instant connectedAt,
        Instant createdAt,
        Instant updatedAt) {
}
