package com.wealthmanager.adapter.rest.dto;

import com.wealthmanager.domain.BrokerAccountStatus;
import com.wealthmanager.domain.BrokerName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConnectBrokerAccountRequest(
        @NotNull Long userId, @NotNull BrokerName broker, @NotBlank String clientId, @NotNull BrokerAccountStatus status) {
}
