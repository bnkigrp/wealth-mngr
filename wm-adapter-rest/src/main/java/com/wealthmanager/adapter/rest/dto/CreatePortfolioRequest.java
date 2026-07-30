package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePortfolioRequest(@NotNull Long userId, @NotBlank String name) {
}
