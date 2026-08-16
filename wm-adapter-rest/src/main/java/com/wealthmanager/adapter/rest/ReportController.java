package com.wealthmanager.adapter.rest;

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

    public ReportController(GeneratePortfolioReportUseCase generatePortfolioReportUseCase) {
        this.generatePortfolioReportUseCase = generatePortfolioReportUseCase;
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/reports/excel")
    public ResponseEntity<byte[]> getExcelReport(@PathVariable Long portfolioId) {
        byte[] report = generatePortfolioReportUseCase.generateExcelReport(portfolioId);
        String filename = "portfolio-" + portfolioId + "-report.xlsx";
        return ResponseEntity.ok()
                .contentType(XLSX_MEDIA_TYPE)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(report);
    }
}
