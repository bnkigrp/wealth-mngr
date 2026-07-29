package com.wealthmanager.domain;

import java.time.Instant;

public record Portfolio(Long id, Long userId, String name, Instant createdAt, Instant updatedAt) {
}
