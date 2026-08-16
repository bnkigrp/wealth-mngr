package com.wealthmanager.domain;

import java.time.Instant;
import java.time.LocalDate;

public record Dividend(
        Long id, Long portfolioId, Long securityId, Money amount, LocalDate paymentDate, Instant createdAt, Instant updatedAt) {
}
