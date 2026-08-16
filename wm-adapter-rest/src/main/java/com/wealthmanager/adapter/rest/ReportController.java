package com.wealthmanager.adapter.rest;

import com.wealthmanager.application.GenerateCapitalGainsReportUseCase;
import com.wealthmanager.application.GenerateDividendReportUseCase;
import com.wealthmanager.application.GenerateHistoricalReportUseCase;
import com.wealthmanager.application.GeneratePortfolioReportUseCase;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {

    private static final MediaType XLSX_MEDIA_TYPE =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final GeneratePortfolioReportUseCase generatePortfolioReportUseCase;
    private final GenerateDividendReportUseCase generateDividendReportUseCase;
    private final GenerateHistoricalReportUseCase generateHistoricalReportUseCase;
    private final GenerateCapitalGainsReportUseCase generateCapitalGainsReportUseCase;

    public ReportController(
            GeneratePortfolioReportUseCase generatePortfolioReportUseCase,
            GenerateDividendReportUseCase generateDividendReportUseCase,
            GenerateHistoricalReportUseCase generateHistoricalReportUseCase,
            GenerateCapitalGainsReportUseCase generateCapitalGainsReportUseCase) {
        this.generatePortfolioReportUseCase = generatePortfolioReportUseCase;
        this.generateDividendReportUseCase = generateDividendReportUseCase;
        this.generateHistoricalReportUseCase = generateHistoricalReportUseCase;
        this.generateCapitalGainsReportUseCase = generateCapitalGainsReportUseCase;
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/reports/excel")
    public ResponseEntity<byte[]> getExcelReport(@PathVariable Long portfolioId) {
        byte[] report = generatePortfolioReportUseCase.generateExcelReport(portfolioId);
        return excelFileResponse(report, "portfolio-" + portfolioId + "-report.xlsx");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/reports/dividends/excel")
    public ResponseEntity<byte[]> getDividendExcelReport(@PathVariable Long portfolioId) {
        byte[] report = generateDividendReportUseCase.generateExcelReport(portfolioId);
        return excelFileResponse(report, "portfolio-" + portfolioId + "-dividends.xlsx");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/reports/historical/excel")
    public ResponseEntity<byte[]> getHistoricalExcelReport(@PathVariable Long portfolioId) {
        byte[] report = generateHistoricalReportUseCase.generateExcelReport(portfolioId);
        return excelFileResponse(report, "portfolio-" + portfolioId + "-historical.xlsx");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/reports/capital-gains/excel")
    public ResponseEntity<byte[]> getCapitalGainsExcelReport(@PathVariable Long portfolioId) {
        byte[] report = generateCapitalGainsReportUseCase.generateExcelReport(portfolioId);
        return excelFileResponse(report, "portfolio-" + portfolioId + "-capital-gains.xlsx");
    }

    private static ResponseEntity<byte[]> excelFileResponse(byte[] report, String filename) {
        return ResponseEntity.ok()
                .contentType(XLSX_MEDIA_TYPE)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(report);
    }
}
