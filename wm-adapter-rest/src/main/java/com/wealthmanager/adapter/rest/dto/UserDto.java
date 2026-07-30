package com.wealthmanager.adapter.rest.dto;

import java.time.Instant;

public record UserDto(Long id, String email, String displayName, Instant createdAt, Instant updatedAt) {
}
