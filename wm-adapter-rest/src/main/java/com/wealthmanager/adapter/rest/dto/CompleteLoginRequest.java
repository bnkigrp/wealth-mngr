package com.wealthmanager.adapter.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CompleteLoginRequest(@NotNull Long userId, @NotBlank String requestToken) {
}
