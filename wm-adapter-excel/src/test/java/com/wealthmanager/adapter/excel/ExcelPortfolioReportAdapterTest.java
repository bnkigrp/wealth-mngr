package com.wealthmanager.adapter.excel;

import static org.assertj.core.api.Assertions.assertThat;

import com.wealthmanager.domain.CapitalGain;
import com.wealthmanager.domain.CapitalGainsReportData;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.DividendReportData;
import com.wealthmanager.domain.DividendReportRow;
import com.wealthmanager.domain.HistoricalReportData;
import com.wealthmanager.domain.Money;
import com.wealthmanager.domain.PortfolioReportData;
import com.wealthmanager.domain.PortfolioReportRow;
import com.wealthmanager.domain.PortfolioSnapshot;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

class ExcelPortfolioReportAdapterTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    private final ExcelPortfolioReportAdapter adapter = new ExcelPortfolioReportAdapter();

    @Test
    void shouldGenerateWorkbookWithTitleHoldingsAndSummary() throws IOException {
        Money avgPrice = new Money(new BigDecimal("100"), "USD");
        Money lastPrice = new Money(new BigDecimal("150"), "USD");
        Money costBasis = new Money(new BigDecimal("1000"), "USD");
        Money marketValue = new Money(new BigDecimal("1500"), "USD");
        Money gainLoss = new Money(new BigDecimal("500"), "USD");
        PortfolioReportRow row = new PortfolioReportRow(
                "INFY", "Infosys", BigDecimal.TEN, avgPrice, lastPrice, costBasis, marketValue, gainLoss,
                new BigDecimal("50.00"));
        CurrencySummary summary = new CurrencySummary(
                "USD", new BigDecimal("1500"), new BigDecimal("1000"), new BigDecimal("500"), new BigDecimal("50.00"));
        PortfolioReportData data = new PortfolioReportData(10L, "Retirement", NOW, List.of(row), List.of(summary));

        byte[] bytes = adapter.generatePortfolioSummaryReport(data);

        assertThat(bytes).isNotEmpty();

        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo("Portfolio Report");
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Retirement");
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).contains("Generated:");

            Row headerRow = sheet.getRow(3);
            assertThat(headerRow.getCell(0).getStringCellValue()).isEqualTo("Symbol");

            Row holdingRow = sheet.getRow(4);
            assertThat(holdingRow.getCell(0).getStringCellValue()).isEqualTo("INFY");
            assertThat(holdingRow.getCell(1).getStringCellValue()).isEqualTo("Infosys");
            assertThat(holdingRow.getCell(2).getNumericCellValue()).isEqualTo(10.0);
            assertThat(holdingRow.getCell(6).getNumericCellValue()).isEqualTo(1500.0);
            assertThat(holdingRow.getCell(7).getNumericCellValue()).isEqualTo(500.0);

            Row summaryHeaderRow = sheet.getRow(6);
            assertThat(summaryHeaderRow.getCell(0).getStringCellValue()).isEqualTo("Currency");

            Row summaryRow = sheet.getRow(7);
            assertThat(summaryRow.getCell(0).getStringCellValue()).isEqualTo("USD");
            assertThat(summaryRow.getCell(1).getNumericCellValue()).isEqualTo(1500.0);
        }
    }

    @Test
    void shouldGenerateWorkbookWithNoHoldings() throws IOException {
        PortfolioReportData data = new PortfolioReportData(10L, "Empty Portfolio", NOW, List.of(), List.of());

        byte[] bytes = adapter.generatePortfolioSummaryReport(data);

        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Empty Portfolio");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("Symbol");
            assertThat(sheet.getRow(5).getCell(0).getStringCellValue()).isEqualTo("Currency");
        }
    }

    @Test
    void shouldGenerateDividendReportWithRowsAndTotals() throws IOException {
        Money amount = new Money(new BigDecimal("25.5"), "USD");
        DividendReportRow row = new DividendReportRow("INFY", "Infosys", amount, LocalDate.parse("2026-01-15"));
        DividendReportData data = new DividendReportData(
                10L, "Retirement", NOW, List.of(row), Map.of("USD", new BigDecimal("25.5")));

        byte[] bytes = adapter.generateDividendReport(data);

        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo("Dividend Report");
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Retirement");

            Row headerRow = sheet.getRow(3);
            assertThat(headerRow.getCell(0).getStringCellValue()).isEqualTo("Symbol");

            Row dividendRow = sheet.getRow(4);
            assertThat(dividendRow.getCell(0).getStringCellValue()).isEqualTo("INFY");
            assertThat(dividendRow.getCell(1).getStringCellValue()).isEqualTo("Infosys");
            assertThat(dividendRow.getCell(2).getNumericCellValue()).isEqualTo(25.5);
            assertThat(dividendRow.getCell(3).getStringCellValue()).isEqualTo("USD");
            assertThat(dividendRow.getCell(4).getStringCellValue()).isEqualTo("2026-01-15");

            Row totalsHeaderRow = sheet.getRow(6);
            assertThat(totalsHeaderRow.getCell(0).getStringCellValue()).isEqualTo("Currency");

            Row totalsRow = sheet.getRow(7);
            assertThat(totalsRow.getCell(0).getStringCellValue()).isEqualTo("USD");
            assertThat(totalsRow.getCell(1).getNumericCellValue()).isEqualTo(25.5);
        }
    }

    @Test
    void shouldGenerateDividendReportWithNoDividends() throws IOException {
        DividendReportData data = new DividendReportData(10L, "Empty Portfolio", NOW, List.of(), Map.of());

        byte[] bytes = adapter.generateDividendReport(data);

        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Empty Portfolio");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("Symbol");
            assertThat(sheet.getRow(5).getCell(0).getStringCellValue()).isEqualTo("Currency");
        }
    }

    @Test
    void shouldGenerateHistoricalReportWithSnapshotRows() throws IOException {
        Money startMoney = new Money(new BigDecimal("1000"), "USD");
        Money endMoney = new Money(new BigDecimal("1500"), "USD");
        PortfolioSnapshot first = new PortfolioSnapshot(
                1L, 10L, LocalDate.parse("2026-01-01"), startMoney, startMoney, new Money(BigDecimal.ZERO, "USD"), NOW);
        PortfolioSnapshot second = new PortfolioSnapshot(
                2L, 10L, LocalDate.parse("2026-02-01"), endMoney, startMoney, new Money(new BigDecimal("500"), "USD"), NOW);
        HistoricalReportData data = new HistoricalReportData(10L, "Retirement", NOW, List.of(first, second));

        byte[] bytes = adapter.generateHistoricalReport(data);

        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo("Historical Report");
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Retirement");

            Row headerRow = sheet.getRow(3);
            assertThat(headerRow.getCell(0).getStringCellValue()).isEqualTo("Date");

            Row firstRow = sheet.getRow(4);
            assertThat(firstRow.getCell(0).getStringCellValue()).isEqualTo("2026-01-01");
            assertThat(firstRow.getCell(1).getStringCellValue()).isEqualTo("USD");
            assertThat(firstRow.getCell(2).getNumericCellValue()).isEqualTo(1000.0);
            assertThat(firstRow.getCell(4).getNumericCellValue()).isEqualTo(0.0);

            Row secondRow = sheet.getRow(5);
            assertThat(secondRow.getCell(0).getStringCellValue()).isEqualTo("2026-02-01");
            assertThat(secondRow.getCell(2).getNumericCellValue()).isEqualTo(1500.0);
            assertThat(secondRow.getCell(4).getNumericCellValue()).isEqualTo(500.0);
        }
    }

    @Test
    void shouldGenerateHistoricalReportWithNoSnapshots() throws IOException {
        HistoricalReportData data = new HistoricalReportData(10L, "Empty Portfolio", NOW, List.of());

        byte[] bytes = adapter.generateHistoricalReport(data);

        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Empty Portfolio");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("Date");
        }
    }

    @Test
    void shouldGenerateCapitalGainsReportWithRowsAndTotals() throws IOException {
        Instant tradedAt = Instant.parse("2026-01-15T09:00:00Z");
        Money proceeds = new Money(new BigDecimal("1500"), "USD");
        Money costBasis = new Money(new BigDecimal("1000"), "USD");
        Money realizedGain = new Money(new BigDecimal("500"), "USD");
        CapitalGain gain = new CapitalGain(30L, "INFY", "Infosys", BigDecimal.TEN, proceeds, costBasis, realizedGain, tradedAt);
        CapitalGainsReportData data = new CapitalGainsReportData(
                10L, "Retirement", NOW, List.of(gain), Map.of("USD", new BigDecimal("500")));

        byte[] bytes = adapter.generateCapitalGainsReport(data);

        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo("Capital Gains Report");
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Retirement");

            Row headerRow = sheet.getRow(3);
            assertThat(headerRow.getCell(0).getStringCellValue()).isEqualTo("Symbol");

            Row gainRow = sheet.getRow(4);
            assertThat(gainRow.getCell(0).getStringCellValue()).isEqualTo("INFY");
            assertThat(gainRow.getCell(1).getStringCellValue()).isEqualTo("Infosys");
            assertThat(gainRow.getCell(2).getNumericCellValue()).isEqualTo(10.0);
            assertThat(gainRow.getCell(3).getNumericCellValue()).isEqualTo(1500.0);
            assertThat(gainRow.getCell(4).getNumericCellValue()).isEqualTo(1000.0);
            assertThat(gainRow.getCell(5).getNumericCellValue()).isEqualTo(500.0);
            assertThat(gainRow.getCell(6).getStringCellValue()).isEqualTo("USD");

            Row totalsHeaderRow = sheet.getRow(6);
            assertThat(totalsHeaderRow.getCell(0).getStringCellValue()).isEqualTo("Currency");

            Row totalsRow = sheet.getRow(7);
            assertThat(totalsRow.getCell(0).getStringCellValue()).isEqualTo("USD");
            assertThat(totalsRow.getCell(1).getNumericCellValue()).isEqualTo(500.0);
        }
    }

    @Test
    void shouldGenerateCapitalGainsReportWithNoGains() throws IOException {
        CapitalGainsReportData data = new CapitalGainsReportData(10L, "Empty Portfolio", NOW, List.of(), Map.of());

        byte[] bytes = adapter.generateCapitalGainsReport(data);

        assertThat(bytes).isNotEmpty();
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).contains("Empty Portfolio");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("Symbol");
        }
    }
}
