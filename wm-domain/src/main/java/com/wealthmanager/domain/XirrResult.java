package com.wealthmanager.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record XirrResult(Long portfolioId, LocalDate asOfDate, Money currentValue, BigDecimal xirrPercent) {
}
