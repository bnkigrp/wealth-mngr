package com.wealthmanager.adapter.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record XirrResultDto(Long portfolioId, LocalDate asOfDate, MoneyDto currentValue, BigDecimal xirrPercent) {
}
