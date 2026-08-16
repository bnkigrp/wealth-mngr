package com.wealthmanager.adapter.excel;

import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.PortfolioReportData;
import com.wealthmanager.domain.PortfolioReportRow;
import com.wealthmanager.ports.PortfolioReportPort;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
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
