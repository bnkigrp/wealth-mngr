package com.wealthmanager.adapter.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CagrResultDto(
        Long portfolioId, LocalDate startDate, LocalDate endDate, MoneyDto startValue, MoneyDto endValue, BigDecimal cagrPercent) {
}
