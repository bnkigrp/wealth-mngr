package com.wealthmanager.domain;

import java.time.Instant;

public record User(Long id, String email, String displayName, Instant createdAt, Instant updatedAt) {
}
