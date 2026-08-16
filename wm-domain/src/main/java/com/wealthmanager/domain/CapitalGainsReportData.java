package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record CapitalGainsReportData(
        Long portfolioId,
        String portfolioName,
        Instant generatedAt,
        List<CapitalGain> capitalGains,
        Map<String, BigDecimal> totalsByCurrency) {
}
