package com.wealthmanager.ports;

import com.wealthmanager.domain.PortfolioReportData;

public interface PortfolioReportPort {

    byte[] generatePortfolioSummaryReport(PortfolioReportData data);
}
