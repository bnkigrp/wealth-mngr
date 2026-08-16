package com.wealthmanager.adapter.excel;

import com.wealthmanager.domain.CapitalGain;
import com.wealthmanager.domain.CapitalGainsReportData;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.DividendReportData;
import com.wealthmanager.domain.DividendReportRow;
import com.wealthmanager.domain.HistoricalReportData;
import com.wealthmanager.domain.PortfolioReportData;
import com.wealthmanager.domain.PortfolioReportRow;
import com.wealthmanager.domain.PortfolioSnapshot;
import com.wealthmanager.ports.PortfolioReportPort;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

@Component
public class ExcelPortfolioReportAdapter implements PortfolioReportPort {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    private static final String[] HOLDINGS_HEADER = {
        "Symbol", "Name", "Quantity", "Avg Price", "Last Price", "Cost Basis", "Market Value", "Gain/Loss",
        "Gain/Loss %"
    };

    private static final String[] SUMMARY_HEADER = {
        "Currency", "Market Value", "Cost Basis", "Gain/Loss", "Gain/Loss %"
    };

    private static final String[] DIVIDEND_HEADER = {"Symbol", "Name", "Amount", "Currency", "Payment Date"};

    private static final String[] DIVIDEND_TOTALS_HEADER = {"Currency", "Total"};

    private static final String[] HISTORICAL_HEADER = {
        "Date", "Currency", "Total Value", "Total Investment", "Total P&L"
    };

    private static final String[] CAPITAL_GAINS_HEADER = {
        "Symbol", "Name", "Quantity", "Proceeds", "Cost Basis", "Realized Gain", "Currency", "Traded At"
    };

    private static final String[] CAPITAL_GAINS_TOTALS_HEADER = {"Currency", "Total Realized Gain"};

    @Override
    public byte[] generatePortfolioSummaryReport(PortfolioReportData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Portfolio Report");
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);

            int rowIndex = 0;
            rowIndex = writeTitleRow(sheet, rowIndex, titleStyle, "Portfolio Report: " + data.portfolioName());
            rowIndex = writeTitleRow(sheet, rowIndex, null, "Generated: " + TIMESTAMP_FORMAT.format(data.generatedAt()));
            rowIndex++;

            rowIndex = writeHeaderRow(sheet, rowIndex, headerStyle, HOLDINGS_HEADER);
            for (PortfolioReportRow reportRow : data.rows()) {
                rowIndex = writeHoldingRow(sheet, rowIndex, reportRow);
            }
            rowIndex++;

            rowIndex = writeHeaderRow(sheet, rowIndex, headerStyle, SUMMARY_HEADER);
            for (CurrencySummary summary : data.currencySummaries()) {
                writeSummaryRow(sheet, rowIndex, summary);
                rowIndex++;
            }

            for (int column = 0; column < HOLDINGS_HEADER.length; column++) {
                sheet.autoSizeColumn(column);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to generate portfolio Excel report", e);
        }
    }

    @Override
    public byte[] generateDividendReport(DividendReportData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Dividend Report");
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);

            int rowIndex = 0;
            rowIndex = writeTitleRow(sheet, rowIndex, titleStyle, "Dividend Report: " + data.portfolioName());
            rowIndex = writeTitleRow(sheet, rowIndex, null, "Generated: " + TIMESTAMP_FORMAT.format(data.generatedAt()));
            rowIndex++;

            rowIndex = writeHeaderRow(sheet, rowIndex, headerStyle, DIVIDEND_HEADER);
            for (DividendReportRow reportRow : data.rows()) {
                rowIndex = writeDividendRow(sheet, rowIndex, reportRow);
            }
            rowIndex++;

            rowIndex = writeHeaderRow(sheet, rowIndex, headerStyle, DIVIDEND_TOTALS_HEADER);
            for (Map.Entry<String, BigDecimal> entry : data.totalsByCurrency().entrySet()) {
                writeDividendTotalRow(sheet, rowIndex, entry.getKey(), entry.getValue());
                rowIndex++;
            }

            for (int column = 0; column < DIVIDEND_HEADER.length; column++) {
                sheet.autoSizeColumn(column);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to generate dividend Excel report", e);
        }
    }

    @Override
    public byte[] generateHistoricalReport(HistoricalReportData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Historical Report");
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);

            int rowIndex = 0;
            rowIndex = writeTitleRow(sheet, rowIndex, titleStyle, "Historical Report: " + data.portfolioName());
            rowIndex = writeTitleRow(sheet, rowIndex, null, "Generated: " + TIMESTAMP_FORMAT.format(data.generatedAt()));
            rowIndex++;

            rowIndex = writeHeaderRow(sheet, rowIndex, headerStyle, HISTORICAL_HEADER);
            for (PortfolioSnapshot snapshot : data.snapshots()) {
                rowIndex = writeSnapshotRow(sheet, rowIndex, snapshot);
            }

            for (int column = 0; column < HISTORICAL_HEADER.length; column++) {
                sheet.autoSizeColumn(column);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to generate historical Excel report", e);
        }
    }

    @Override
    public byte[] generateCapitalGainsReport(CapitalGainsReportData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("Capital Gains Report");
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);

            int rowIndex = 0;
            rowIndex = writeTitleRow(sheet, rowIndex, titleStyle, "Capital Gains Report: " + data.portfolioName());
            rowIndex = writeTitleRow(sheet, rowIndex, null, "Generated: " + TIMESTAMP_FORMAT.format(data.generatedAt()));
            rowIndex++;

            rowIndex = writeHeaderRow(sheet, rowIndex, headerStyle, CAPITAL_GAINS_HEADER);
            for (CapitalGain capitalGain : data.capitalGains()) {
                rowIndex = writeCapitalGainRow(sheet, rowIndex, capitalGain);
            }
            rowIndex++;

            rowIndex = writeHeaderRow(sheet, rowIndex, headerStyle, CAPITAL_GAINS_TOTALS_HEADER);
            for (Map.Entry<String, BigDecimal> entry : data.totalsByCurrency().entrySet()) {
                writeDividendTotalRow(sheet, rowIndex, entry.getKey(), entry.getValue());
                rowIndex++;
            }

            for (int column = 0; column < CAPITAL_GAINS_HEADER.length; column++) {
                sheet.autoSizeColumn(column);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to generate capital gains Excel report", e);
        }
    }

    private static int writeCapitalGainRow(XSSFSheet sheet, int rowIndex, CapitalGain capitalGain) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(capitalGain.symbol());
        row.createCell(1).setCellValue(capitalGain.securityName());
        row.createCell(2).setCellValue(capitalGain.quantity().doubleValue());
        row.createCell(3).setCellValue(capitalGain.proceeds().amount().doubleValue());
        row.createCell(4).setCellValue(capitalGain.costBasis().amount().doubleValue());
        row.createCell(5).setCellValue(capitalGain.realizedGain().amount().doubleValue());
        row.createCell(6).setCellValue(capitalGain.realizedGain().currency());
        row.createCell(7).setCellValue(TIMESTAMP_FORMAT.format(capitalGain.tradedAt()));
        return rowIndex + 1;
    }

    private static int writeSnapshotRow(XSSFSheet sheet, int rowIndex, PortfolioSnapshot snapshot) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(snapshot.snapshotDate().toString());
        row.createCell(1).setCellValue(snapshot.totalValue().currency());
        row.createCell(2).setCellValue(snapshot.totalValue().amount().doubleValue());
        row.createCell(3).setCellValue(snapshot.totalInvestment().amount().doubleValue());
        row.createCell(4).setCellValue(snapshot.totalPnl().amount().doubleValue());
        return rowIndex + 1;
    }

    private static int writeDividendRow(XSSFSheet sheet, int rowIndex, DividendReportRow reportRow) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(reportRow.symbol());
        row.createCell(1).setCellValue(reportRow.securityName());
        row.createCell(2).setCellValue(reportRow.amount().amount().doubleValue());
        row.createCell(3).setCellValue(reportRow.amount().currency());
        row.createCell(4).setCellValue(reportRow.paymentDate().toString());
        return rowIndex + 1;
    }

    private static void writeDividendTotalRow(XSSFSheet sheet, int rowIndex, String currency, BigDecimal total) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(currency);
        row.createCell(1).setCellValue(total.doubleValue());
    }

    private static int writeTitleRow(XSSFSheet sheet, int rowIndex, CellStyle style, String text) {
        Row row = sheet.createRow(rowIndex);
        Cell cell = row.createCell(0);
        cell.setCellValue(text);
        if (style != null) {
            cell.setCellStyle(style);
        }
        return rowIndex + 1;
    }

    private static int writeHeaderRow(XSSFSheet sheet, int rowIndex, CellStyle headerStyle, String[] headers) {
        Row row = sheet.createRow(rowIndex);
        for (int column = 0; column < headers.length; column++) {
            Cell cell = row.createCell(column);
            cell.setCellValue(headers[column]);
            cell.setCellStyle(headerStyle);
        }
        return rowIndex + 1;
    }

    private static int writeHoldingRow(XSSFSheet sheet, int rowIndex, PortfolioReportRow reportRow) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(reportRow.symbol());
        row.createCell(1).setCellValue(reportRow.securityName());
        row.createCell(2).setCellValue(reportRow.quantity().doubleValue());
        row.createCell(3).setCellValue(reportRow.averagePrice().amount().doubleValue());
        row.createCell(4).setCellValue(reportRow.lastPrice().amount().doubleValue());
        row.createCell(5).setCellValue(reportRow.costBasis().amount().doubleValue());
        row.createCell(6).setCellValue(reportRow.marketValue().amount().doubleValue());
        row.createCell(7).setCellValue(reportRow.gainLoss().amount().doubleValue());
        row.createCell(8).setCellValue(reportRow.gainLossPercent().doubleValue());
        return rowIndex + 1;
    }

    private static void writeSummaryRow(XSSFSheet sheet, int rowIndex, CurrencySummary summary) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(summary.currency());
        row.createCell(1).setCellValue(summary.marketValue().doubleValue());
        row.createCell(2).setCellValue(summary.costBasis().doubleValue());
        row.createCell(3).setCellValue(summary.gainLoss().doubleValue());
        row.createCell(4).setCellValue(summary.gainLossPercent().doubleValue());
    }

    private static CellStyle titleStyle(XSSFWorkbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        return style;
    }

    private static CellStyle headerStyle(XSSFWorkbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        return style;
    }
}
