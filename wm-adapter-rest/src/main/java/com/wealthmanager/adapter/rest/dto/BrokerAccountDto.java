package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import java.time.Instant;

public record BrokerAccountDto(
        Long id,
        Long userId,
        BrokerName broker,
        String clientId,
        BrokerAccountStatus status,
        Instant connectedAt,
        Instant createdAt,
        Instant updatedAt) {
}
