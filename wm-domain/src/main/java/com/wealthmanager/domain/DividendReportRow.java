package com.wealthmanager.domain;

import java.time.LocalDate;

public record DividendReportRow(String symbol, String securityName, Money amount, LocalDate paymentDate) {
}
