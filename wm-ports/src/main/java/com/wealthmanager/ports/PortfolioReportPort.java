package com.wealthmanager.ports;

import com.wealthmanager.domain.CapitalGainsReportData;
import com.wealthmanager.domain.DividendReportData;
import com.wealthmanager.domain.HistoricalReportData;
import com.wealthmanager.domain.PortfolioReportData;

public interface PortfolioReportPort {

    byte[] generatePortfolioSummaryReport(PortfolioReportData data);

    byte[] generateDividendReport(DividendReportData data);

    byte[] generateHistoricalReport(HistoricalReportData data);

    byte[] generateCapitalGainsReport(CapitalGainsReportData data);
}
