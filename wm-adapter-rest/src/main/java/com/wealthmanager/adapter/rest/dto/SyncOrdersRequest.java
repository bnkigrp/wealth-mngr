package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.constraints.NotNull;

public record SyncOrdersRequest(@NotNull Long brokerAccountId) {
}
