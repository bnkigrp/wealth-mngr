package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CagrResult(
        Long portfolioId, LocalDate startDate, LocalDate endDate, Money startValue, Money endValue, BigDecimal cagrPercent) {
}
