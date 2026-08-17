package com.wealthmanager.adapter.rest.dto;

import java.time.Instant;

public record GeneratedReportDto(Long id, Long portfolioId, String reportType, String filename, Instant generatedAt) {
}
