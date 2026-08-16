package com.wealthmanager.adapter.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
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
}
