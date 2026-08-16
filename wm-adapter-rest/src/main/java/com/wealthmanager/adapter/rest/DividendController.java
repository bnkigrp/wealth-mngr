package com.wealthmanager.adapter.rest;

import com.wealthmanager.adapter.rest.dto.AddDividendRequest;
import com.wealthmanager.adapter.rest.dto.ApiResponse;
import com.wealthmanager.adapter.rest.dto.DividendDto;
import com.wealthmanager.adapter.rest.mapper.DividendDtoMapper;
import com.wealthmanager.adapter.rest.mapper.MoneyDtoMapper;
import com.wealthmanager.application.CalculateDividendTotalsUseCase;
import com.wealthmanager.application.DividendService;
import com.wealthmanager.domain.Dividend;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DividendController {

    private final DividendService dividendService;
    private final CalculateDividendTotalsUseCase calculateDividendTotalsUseCase;
    private final DividendDtoMapper dividendDtoMapper;
    private final MoneyDtoMapper moneyDtoMapper;

    public DividendController(
            DividendService dividendService,
            CalculateDividendTotalsUseCase calculateDividendTotalsUseCase,
            DividendDtoMapper dividendDtoMapper,
            MoneyDtoMapper moneyDtoMapper) {
        this.dividendService = dividendService;
        this.calculateDividendTotalsUseCase = calculateDividendTotalsUseCase;
        this.dividendDtoMapper = dividendDtoMapper;
        this.moneyDtoMapper = moneyDtoMapper;
    }

    @PostMapping("/api/v1/portfolios/{portfolioId}/dividends")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<DividendDto> addDividend(
            @PathVariable Long portfolioId, @Valid @RequestBody AddDividendRequest request) {
        Dividend dividend = dividendService.addDividend(
                portfolioId, request.securityId(), moneyDtoMapper.toDomain(request.amount()), request.paymentDate());
        return ApiResponse.success(dividendDtoMapper.toDto(dividend), "Dividend added successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/dividends")
    public ApiResponse<List<DividendDto>> listDividends(@PathVariable Long portfolioId) {
        List<DividendDto> dividends =
                dividendService.listDividends(portfolioId).stream().map(dividendDtoMapper::toDto).toList();
        return ApiResponse.success(dividends, "Dividends retrieved successfully.");
    }

    @GetMapping("/api/v1/portfolios/{portfolioId}/dividends/total")
    public ApiResponse<Map<String, BigDecimal>> calculateDividendTotals(@PathVariable Long portfolioId) {
        Map<String, BigDecimal> totals = calculateDividendTotalsUseCase.calculateDividendTotals(portfolioId);
        return ApiResponse.success(totals, "Dividend totals calculated successfully.");
    }
}
