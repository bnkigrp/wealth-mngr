package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.constraints.NotNull;

public record SyncPortfolioRequest(@NotNull Long brokerAccountId) {
}
