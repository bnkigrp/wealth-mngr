package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.CurrencySummaryDto;
import com.wealthmanager.adapter.rest.dto.PortfolioSummaryDto;
import com.wealthmanager.domain.CurrencySummary;
import com.wealthmanager.domain.PortfolioSummary;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PortfolioSummaryDtoMapper {

    PortfolioSummaryDto toDto(PortfolioSummary portfolioSummary);

    CurrencySummaryDto toDto(CurrencySummary currencySummary);
}
