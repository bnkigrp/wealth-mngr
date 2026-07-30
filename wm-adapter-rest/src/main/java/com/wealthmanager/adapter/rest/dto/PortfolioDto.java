package com.wealthmanager.adapter.rest.dto;

import java.time.Instant;

public record PortfolioDto(Long id, Long userId, String name, Instant createdAt, Instant updatedAt) {
}
