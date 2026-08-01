package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.constraints.NotNull;

public record SyncPositionsRequest(@NotNull Long brokerAccountId) {
}
