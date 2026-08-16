package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record DividendReportData(
        Long portfolioId,
        String portfolioName,
        Instant generatedAt,
        List<DividendReportRow> rows,
        Map<String, BigDecimal> totalsByCurrency) {
}
