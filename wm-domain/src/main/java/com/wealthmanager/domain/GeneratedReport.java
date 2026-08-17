package com.wealthmanager.domain;

import java.time.Instant;

public record GeneratedReport(
        Long id, Long portfolioId, String reportType, String filename, byte[] content, Instant generatedAt) {
}
