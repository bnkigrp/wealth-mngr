package com.wealthmanager.adapter.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.application.GenerateCapitalGainsReportUseCase;
import com.wealthmanager.application.GenerateDividendReportUseCase;
import com.wealthmanager.application.GenerateHistoricalReportUseCase;
import com.wealthmanager.application.GeneratePortfolioReportUseCase;
import com.wealthmanager.application.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReportController.class)
@Import(GlobalExceptionHandler.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GeneratePortfolioReportUseCase generatePortfolioReportUseCase;

    @MockitoBean
    private GenerateDividendReportUseCase generateDividendReportUseCase;

    @MockitoBean
    private GenerateHistoricalReportUseCase generateHistoricalReportUseCase;

    @MockitoBean
    private GenerateCapitalGainsReportUseCase generateCapitalGainsReportUseCase;

    @Test
    void shouldReturnExcelReportBytes() throws Exception {
        byte[] reportBytes = {1, 2, 3, 4};
        when(generatePortfolioReportUseCase.generateExcelReport(10L)).thenReturn(reportBytes);

        mockMvc.perform(get("/api/v1/portfolios/10/reports/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"portfolio-10-report.xlsx\""));
    }

    @Test
    void shouldReturnNotFoundWhenPortfolioMissing() throws Exception {
        when(generatePortfolioReportUseCase.generateExcelReport(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/reports/excel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldReturnDividendExcelReportBytes() throws Exception {
        byte[] reportBytes = {5, 6, 7, 8};
        when(generateDividendReportUseCase.generateExcelReport(10L)).thenReturn(reportBytes);

        mockMvc.perform(get("/api/v1/portfolios/10/reports/dividends/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(
                        "Content-Disposition", "attachment; filename=\"portfolio-10-dividends.xlsx\""));
    }

    @Test
    void shouldReturnNotFoundWhenPortfolioMissingForDividendReport() throws Exception {
        when(generateDividendReportUseCase.generateExcelReport(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/reports/dividends/excel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldReturnHistoricalExcelReportBytes() throws Exception {
        byte[] reportBytes = {9, 10, 11, 12};
        when(generateHistoricalReportUseCase.generateExcelReport(10L)).thenReturn(reportBytes);

        mockMvc.perform(get("/api/v1/portfolios/10/reports/historical/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(
                        "Content-Disposition", "attachment; filename=\"portfolio-10-historical.xlsx\""));
    }

    @Test
    void shouldReturnNotFoundWhenPortfolioMissingForHistoricalReport() throws Exception {
        when(generateHistoricalReportUseCase.generateExcelReport(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/reports/historical/excel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }

    @Test
    void shouldReturnCapitalGainsExcelReportBytes() throws Exception {
        byte[] reportBytes = {13, 14, 15, 16};
        when(generateCapitalGainsReportUseCase.generateExcelReport(10L)).thenReturn(reportBytes);

        mockMvc.perform(get("/api/v1/portfolios/10/reports/capital-gains/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(
                        "Content-Disposition", "attachment; filename=\"portfolio-10-capital-gains.xlsx\""));
    }

    @Test
    void shouldReturnNotFoundWhenPortfolioMissingForCapitalGainsReport() throws Exception {
        when(generateCapitalGainsReportUseCase.generateExcelReport(10L))
                .thenThrow(new NotFoundException("Portfolio not found: 10"));

        mockMvc.perform(get("/api/v1/portfolios/10/reports/capital-gains/excel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }
}
